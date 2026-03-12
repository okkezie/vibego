package com.vibego.logistics.service;

import com.vibego.logistics.dto.RequestDto;
import com.vibego.logistics.enums.DriverStatus;
import com.vibego.logistics.enums.ProfileType;
import com.vibego.logistics.enums.RequestStatus;
import com.vibego.logistics.enums.VehicleStatus;
import com.vibego.logistics.event.NotificationEvent;
import com.vibego.logistics.event.RequestEvent;
import com.vibego.logistics.model.*;
import com.vibego.logistics.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
@Slf4j
public class RequestService {

    private final RequestRepository requestRepository;

    private final VehicleRepository vehicleRepository;

    private final DriverRepository driverRepository;

    private final VehicleDriverRepository vehicleDriverRepository;

    private final NotificationRepository notificationRepository;

    private final OrderRepository orderRepository;

    private final ApplicationEventPublisher eventPublisher;

    private final WebSocketNotificationService wsNotificationService;

    private final UserRepository userRepository;

    @Transactional
    public RequestDto createRequest(RequestDto requestDto) {
        log.info("Creating request for user: {}", requestDto.getUserId());
        Request request = mapToEntity(requestDto);
        request.setStatus(RequestStatus.PENDING);
        Request saved = requestRepository.save(request);

        // Publish event - WebSocket notification moved to event listener
        eventPublisher.publishEvent(new RequestEvent(this, saved.getId(), saved.getUserId()));

        log.info("Request created with ID: {} and status: {}", saved.getId(), saved.getStatus());
        return mapToDto(saved);
    }

    @Async
    @Transactional
    public void processRequest(Long requestId) {
        log.info("Starting processing for request ID: {}", requestId);
        Optional<Request> optionalRequest = requestRepository.findById(requestId);
        if (optionalRequest.isEmpty()) {
            log.warn("Request ID {} not found, skipping processing", requestId);
            return;
        }
        Request request = optionalRequest.get();
        request.setStatus(RequestStatus.PROCESSING);
        requestRepository.save(request);
        log.info("Request {} status updated to PROCESSING", requestId);

        // WS: notify customer of PROCESSING status
        wsNotificationService.notifyRequestUpdate(
                request.getUserId(), requestId,
                RequestStatus.PROCESSING.name(),
                "Your request #" + requestId + " is being processed");
        wsNotificationService.broadcastRequestUpdate(
                requestId,
                RequestStatus.PROCESSING.name(),
                "Request #" + requestId + " is being processed");

        if (request.getCallbackUrl() != null) {
            log.info("Callback to {} with status: {}", request.getCallbackUrl(), request.getStatus());
        }

        List<Vehicle> suitableVehicles = findSuitableVehicles(request);
        log.info("Found {} suitable vehicles for request {}", suitableVehicles.size(), requestId);
        List<DriverProfile> availableDrivers = findAvailableDrivers(request, suitableVehicles);
        log.info("Found {} available drivers for request {}", availableDrivers.size(), requestId);

        // ensure we start with a clean notified driver set per request processing
        request.getNotifiedDrivers().clear();

        eventPublisher.publishEvent(new NotificationEvent(this, request, availableDrivers));
        log.info("Published notification event for request {}", requestId);

        request.setStatus(RequestStatus.DRIVERS_NOTIFIED);
        request.setDriversNotified(availableDrivers.size());
        request.setDriversFound(availableDrivers.size());
        requestRepository.save(request);
        log.info("Request {} status updated to DRIVERS_NOTIFIED with {} drivers notified", requestId, availableDrivers.size());

        // WS: notify customer that drivers have been notified
        wsNotificationService.notifyRequestUpdate(
                request.getUserId(), requestId,
                RequestStatus.DRIVERS_NOTIFIED.name(),
                availableDrivers.size() + " driver(s) have been notified for request #" + requestId);
        wsNotificationService.broadcastRequestUpdate(
                requestId,
                RequestStatus.DRIVERS_NOTIFIED.name(),
                availableDrivers.size() + " driver(s) have been notified for request #" + requestId);

        if (request.getCallbackUrl() != null) {
            log.info("Callback to {} with status: {}", request.getCallbackUrl(), request.getStatus());
        }
        log.info("Completed processing for request ID: {}", requestId);
    }

    private List<Vehicle> findSuitableVehicles(Request request) {
        // Simple matching based on capacity and type
        String requiredType = determineVehicleType(request.getWeight(), request.getPackageType());
        return vehicleRepository.findByTypeAndStatus(requiredType, VehicleStatus.AVAILABLE);
    }

    private String determineVehicleType(Double weight, String packageType) {
        if (weight != null && weight > 1000) return "TRUCK";
        if (weight != null && weight > 100) return "VAN";
        return "BIKE";
    }

    private static final double DEFAULT_MATCH_RADIUS_KM = 15.0;

    private static final double DEFAULT_DESTINATION_RADIUS_KM = 25.0;

    private List<DriverProfile> findAvailableDrivers(Request request, List<Vehicle> vehicles) {
        // Find drivers linked to these vehicles who are available
        Set<Long> vehicleIds = vehicles.stream().map(Vehicle::getId).collect(Collectors.toSet());
        List<VehicleDriver> assignments = vehicleDriverRepository.findAll().stream()
                .filter(vd -> vehicleIds.contains(vd.getVehicleId()))
                .toList();
        Set<Long> driverIdsFromAssignments = assignments.stream().map(VehicleDriver::getDriverId).collect(Collectors.toSet());
        
        // Also consider drivers who have an activeVehicleId matching our suitable vehicles
        List<DriverProfile> allDrivers = driverRepository.findAll();
        Set<Long> driverIdsFromActiveVehicle = allDrivers.stream()
                .filter(d -> d.getActiveVehicleId() != null && vehicleIds.contains(d.getActiveVehicleId()))
                .map(DriverProfile::getId)
                .collect(Collectors.toSet());

        Set<Long> combinedDriverIds = Stream.concat(driverIdsFromAssignments.stream(), driverIdsFromActiveVehicle.stream())
                .collect(Collectors.toSet());

        return allDrivers.stream()
                .filter(d -> combinedDriverIds.contains(d.getId()))
                .filter(d -> d.getStatus() == DriverStatus.AVAILABLE)
                .collect(Collectors.toList());
    }

    private boolean isDriverNearRequest(Request request, DriverProfile driver) {
        Long vehicleId = driver.getActiveVehicleId();
        if (vehicleId != null) {
            return vehicleRepository.findById(vehicleId)
                    .filter(v -> v.getCurrentLatitude() != null && v.getCurrentLongitude() != null)
                    .map(v -> {
                        boolean nearPickup = isWithinRadius(request.getPickupLocation(), v.getCurrentLatitude(), v.getCurrentLongitude(), request.getPickupLatitude(), request.getPickupLongitude());
                        return nearPickup && isWithinDestinationRadius(request, v.getCurrentLatitude(), v.getCurrentLongitude());
                    })
                    .orElse(false);
        }
        if (driver.getUser() == null) {
            return false;
        }
        return userRepository.findById(driver.getUser().getId())
                .filter(u -> u.getCurrentLatitude() != null && u.getCurrentLongitude() != null)
                .map(u -> {
                    boolean nearPickup = isWithinRadius(request.getPickupLocation(), u.getCurrentLatitude(), u.getCurrentLongitude(), request.getPickupLatitude(), request.getPickupLongitude());
                    return nearPickup && isWithinDestinationRadius(request, u.getCurrentLatitude(), u.getCurrentLongitude());
                })
                .orElse(false);
    }

    private boolean isWithinDestinationRadius(Request request, Double driverLat, Double driverLng) {
        double[] destinationCoords = parseCoordinates(request.getDeliveryLocation(), request.getDeliveryLatitude(), request.getDeliveryLongitude());
        if (destinationCoords == null) {
            return true;
        }
        double distanceKm = haversineKm(destinationCoords[0], destinationCoords[1], driverLat, driverLng);
        return distanceKm <= DEFAULT_DESTINATION_RADIUS_KM;
    }

    private boolean isWithinRadius(String pickupLocation, Double driverLat, Double driverLng, Double pickupLat, Double pickupLng) {
        if (driverLat == null || driverLng == null) {
            return false;
        }
        double[] coords = parseCoordinates(pickupLocation, pickupLat, pickupLng);
        if (coords == null) {
            return true;
        }
        double distanceKm = haversineKm(coords[0], coords[1], driverLat, driverLng);
        return distanceKm <= DEFAULT_MATCH_RADIUS_KM;
    }

    private double[] parseCoordinates(String location, Double pickupLat, Double pickupLng) {
        if (pickupLat != null && pickupLng != null) {
            return new double[] { pickupLat, pickupLng };
        }
        if (location == null) {
            return null;
        }
        String[] parts = location.split(",");
        if (parts.length != 2) {
            return null;
        }
        try {
            double lat = Double.parseDouble(parts[0].trim());
            double lng = Double.parseDouble(parts[1].trim());
            return new double[] { lat, lng };
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        final double earthRadiusKm = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return earthRadiusKm * c;
    }

    @Transactional
    public RequestDto getRequestStatus(Long id) {
        return requestRepository.findById(id)
                .map(this::mapToDto)
                .orElseThrow(() -> new RuntimeException("Request not found"));
    }

    @Transactional(readOnly = true)
    public List<RequestDto> getAllRequests() {
        return requestRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public RequestDto updateRequestStatus(Long id, RequestStatus status) {
        Request request = requestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Request not found"));
        request.setStatus(status);
        Request saved = requestRepository.save(request);

        // WS: notify customer of status change
        wsNotificationService.notifyRequestUpdate(
                saved.getUserId(), saved.getId(),
                status.name(),
                "Request #" + saved.getId() + " status updated to " + status.name());

        return mapToDto(saved);
    }

    // Map methods
    private Request mapToEntity(RequestDto dto) {
        Request entity = new Request();
        entity.setUserId(dto.getUserId());
        entity.setPackageType(dto.getPackageType());
        entity.setWeight(dto.getWeight());
        entity.setFragility(dto.getFragility());
        entity.setDescription(dto.getDescription());
        entity.setUrgency(dto.getUrgency());
        entity.setCategory(dto.getCategory());
        entity.setPickupLocation(dto.getPickupLocation());
        entity.setPickupLatitude(dto.getPickupLatitude());
        entity.setPickupLongitude(dto.getPickupLongitude());
        entity.setDeliveryLocation(dto.getDeliveryLocation());
        entity.setDeliveryLatitude(dto.getDeliveryLatitude());
        entity.setDeliveryLongitude(dto.getDeliveryLongitude());
        entity.setCallbackUrl(dto.getCallbackUrl());
        // etc.
        return entity;
    }

    private RequestDto mapToDto(Request entity) {
        RequestDto dto = new RequestDto();
        dto.setId(entity.getId());
        dto.setUserId(entity.getUserId());
        dto.setPackageType(entity.getPackageType());
        dto.setWeight(entity.getWeight());
        dto.setFragility(entity.getFragility());
        dto.setDescription(entity.getDescription());
        dto.setUrgency(entity.getUrgency());
        dto.setCategory(entity.getCategory());
        dto.setPickupLocation(entity.getPickupLocation());
        dto.setPickupLatitude(entity.getPickupLatitude());
        dto.setPickupLongitude(entity.getPickupLongitude());
        dto.setDeliveryLocation(entity.getDeliveryLocation());
        dto.setDeliveryLatitude(entity.getDeliveryLatitude());
        dto.setDeliveryLongitude(entity.getDeliveryLongitude());
        dto.setOrderId(entity.getOrderId());
        if (entity.getOrderId() != null) {
            orderRepository.findById(entity.getOrderId())
                    .map(order -> order.getStatus().name())
                    .ifPresent(dto::setOrderStatus);
        }
        dto.setStatus(entity.getStatus());
        dto.setDriversNotified(entity.getDriversNotified());
        dto.setDriversAccepted(entity.getDriversAccepted());
        dto.setDriversFound(entity.getDriversFound());
        dto.setCallbackUrl(entity.getCallbackUrl());
        dto.setNotifiedDrivers(entity.getNotifiedDrivers());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        return dto;
    }
}

