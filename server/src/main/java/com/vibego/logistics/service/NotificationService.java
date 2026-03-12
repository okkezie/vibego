package com.vibego.logistics.service;

import com.vibego.logistics.dto.NotificationDto;
import com.vibego.logistics.enums.DriverStatus;
import com.vibego.logistics.enums.NotificationStatus;
import com.vibego.logistics.enums.OrderStatus;
import com.vibego.logistics.enums.RequestStatus;
import com.vibego.logistics.event.NotificationResponseEvent;
import com.vibego.logistics.model.*;
import com.vibego.logistics.repository.*;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;

    private final RequestRepository requestRepository;

    private final OrderRepository orderRepository;

    private final DriverRepository driverRepository;

    private final VehicleDriverRepository vehicleDriverRepository;

    private final ApplicationEventPublisher eventPublisher;

    private final WebSocketNotificationService wsNotificationService;

    private final UserRepository userRepository;

    public List<NotificationDto> getDriverNotifications(Long driverId) {
        log.info("Fetching notifications for driver: {}", driverId);
        List<Notification> notifications = notificationRepository.findByDriverId(driverId);
        log.info("Found {} notifications for driver {}", notifications.size(), driverId);
        return notifications.stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Transactional
    public NotificationDto respondToNotification(Long notificationId, boolean accept, Long driverId) {
        log.info("Responding to notification {} from driver {} (accept: {})", notificationId, driverId, accept);
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        if (!notification.getDriverId().equals(driverId)) {
            log.error("Unauthorized access attempt by driver {} to notification {}", driverId, notificationId);
            throw new RuntimeException("Unauthorized");
        }

        if (accept) {
            notification.setStatus(NotificationStatus.ACCEPTED);
        } else {
            notification.setStatus(NotificationStatus.DECLINED);
        }
        Notification saved = notificationRepository.save(notification);

        eventPublisher.publishEvent(new NotificationResponseEvent(this, notificationId, accept, driverId, notification.getRequestId()));
        log.info("Published response event for notification {} (accept: {})", notificationId, accept);
        return mapToDto(saved);
    }

    private void createOrderForRequest(Long requestId, Long driverId) {
        // Find selected vehicle for driver or fallback
        Long vehicleId = driverRepository.findById(driverId)
                .map(DriverProfile::getActiveVehicleId)
                .orElse(null);
        if (vehicleId == null) {
            vehicleId = vehicleDriverRepository.findByDriverIdAndStatus(driverId, DriverStatus.AVAILABLE)
                    .stream()
                    .findFirst()
                    .map(VehicleDriver::getVehicleId)
                    .orElse(null);
        }
        if (vehicleId != null) {
            Order order = new Order();
            order.setRequestId(requestId);
            order.setDriverId(driverId);
            order.setVehicleId(vehicleId);
            order.setStatus(OrderStatus.ACCEPTED);
            Order savedOrder = orderRepository.save(order);
            log.info("Created order {} for request {} and driver {}", savedOrder.getId(), requestId, driverId);

            // Update request
            Request request = requestRepository.findById(requestId).orElseThrow();
            request.setOrderId(savedOrder.getId());
            request.setStatus(RequestStatus.ORDER_CREATED);
            request.setDriversAccepted(request.getDriversAccepted() + 1);
            requestRepository.save(request);
            log.info("Updated request {} with order and status ORDER_CREATED", requestId);

            // WS: notify the customer that their request has an order
            wsNotificationService.notifyRequestUpdate(
                    request.getUserId(), requestId,
                    RequestStatus.ORDER_CREATED.name(),
                    "A driver accepted your request #" + requestId + " — order #" + savedOrder.getId() + " created");
            wsNotificationService.broadcastRequestUpdate(
                    requestId,
                    RequestStatus.ORDER_CREATED.name(),
                    "Request #" + requestId + " accepted — order #" + savedOrder.getId() + " created");

            // WS: notify the driver about their new order
            String driverUsername = resolveDriverUsername(driverId);
            if (driverUsername != null) {
                wsNotificationService.notifyOrderUpdate(
                        driverUsername, savedOrder.getId(),
                        OrderStatus.ACCEPTED.name(),
                        "Order #" + savedOrder.getId() + " created for request #" + requestId);
            }
        } else {
            log.warn("No available vehicle found for driver {} on request {}", driverId, requestId);
        }
    }

    private void updateRequestAfterAccept(Long requestId, Long driverId) {
        // Could mark driver busy etc.
        DriverProfile driver = driverRepository.findById(driverId).orElseThrow();
        driver.setStatus(DriverStatus.BUSY);
        driverRepository.save(driver);
        log.info("Updated driver {} status to BUSY after accepting request {}", driverId, requestId);
    }

    private NotificationDto mapToDto(Notification entity) {
        NotificationDto dto = new NotificationDto();
        dto.setId(entity.getId());
        dto.setDriverId(entity.getDriverId());
        dto.setRequestId(entity.getRequestId());
        dto.setMessage(entity.getMessage());
        dto.setType(entity.getType());
        dto.setStatus(entity.getStatus());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setExpiresAt(entity.getExpiresAt());
        return dto;
    }

    @Async
    public void notifyDrivers(Request request, List<DriverProfile> drivers) {
        log.info("Notifying {} drivers for request {}", drivers.size(), request.getId());
        for (DriverProfile driver : drivers) {
            Notification notification = new Notification();
            notification.setDriverId(driver.getId());
            notification.setRequestId(request.getId());
            notification.setMessage("New delivery request: " + request.getDescription() + ". Weight: " + request.getWeight() + "kg. Accept?");
            notification.setType("NEW_REQUEST");
            notification.setExpiresAt(LocalDateTime.now().plusMinutes(30));
            Notification saved = notificationRepository.save(notification);
            request.getNotifiedDrivers().add(driver.getId());
            log.debug("Sent notification to driver {} for request {}", driver.getId(), request.getId());

            // WS: push real-time notification to the driver's user account
            String driverUsername = resolveDriverUsername(driver);
            if (driverUsername != null) {
                String message = notification.getMessage();
                if (driver.getActiveVehicleId() != null) {
                    message = message + " (Vehicle " + driver.getActiveVehicleId() + ")";
                }
                wsNotificationService.notifyNewDriverNotification(
                        driverUsername, saved.getId(), request.getId(),
                        message);
            }
        }
        log.info("Completed notifying drivers for request {}", request.getId());
    }

    @Async
    @Transactional
    public void processNotificationResponse(Long notificationId, boolean accept, Long driverId, Long requestId) {
        log.info("Processing async notification response for ID {} (accept: {}, driver: {}, request: {})", notificationId, accept, driverId, requestId);
        if (accept) {
            createOrderForRequest(requestId, driverId);
            updateRequestAfterAccept(requestId, driverId);
        } else {
            log.info("Declined notification {}, updating request decline tracking", notificationId);
            updateRequestAfterDecline(requestId);
        }
        log.info("Completed async processing for notification response {}", notificationId);
    }

    /**
     * Resolve a driver profile's associated username.
     */
    private String resolveDriverUsername(DriverProfile driver) {
        if (driver.getUser() == null) return null;
        return driver.getUser().getUsername();
    }

    /**
     * Resolve a driver ID to the associated username.
     */
    private String resolveDriverUsername(Long driverId) {
        return driverRepository.findById(driverId)
                .map(this::resolveDriverUsername)
                .orElse(null);
    }

    private void updateRequestAfterDecline(Long requestId) {
        Request request = requestRepository.findById(requestId).orElseThrow();

        // Count how many notifications for this request have been declined
        List<Notification> allNotifications = notificationRepository.findByRequestId(requestId);
        long declinedCount = allNotifications.stream()
                .filter(n -> n.getStatus() == NotificationStatus.DECLINED)
                .count();
        long totalNotified = allNotifications.size();

        log.info("Request {} — {}/{} drivers declined", requestId, declinedCount, totalNotified);

        // If ALL notified drivers have declined, mark the request as FAILED
        if (declinedCount >= totalNotified && totalNotified > 0) {
            request.setStatus(RequestStatus.FAILED);
            requestRepository.save(request);
            log.info("All drivers declined request {} — status set to FAILED", requestId);

            // WS: notify the customer that all drivers declined
            wsNotificationService.notifyRequestUpdate(
                    request.getUserId(), requestId,
                    RequestStatus.FAILED.name(),
                    "All drivers declined your request #" + requestId + " — no delivery available");
            wsNotificationService.broadcastRequestUpdate(
                    requestId,
                    RequestStatus.FAILED.name(),
                    "Request #" + requestId + " failed — no drivers accepted");
        } else {
            requestRepository.save(request);

            // WS: notify the customer that a driver declined (but others may still accept)
            wsNotificationService.notifyRequestUpdate(
                    request.getUserId(), requestId,
                    request.getStatus().name(),
                    "A driver declined request #" + requestId + " (" + declinedCount + "/" + totalNotified + " declined)");
            wsNotificationService.broadcastRequestUpdate(
                    requestId,
                    request.getStatus().name(),
                    "Driver declined request #" + requestId + " (" + declinedCount + "/" + totalNotified + ")");
        }
    }
}

