package com.vibego.logistics.service;

import com.vibego.logistics.dto.LocationDto;
import com.vibego.logistics.model.DriverProfile;
import com.vibego.logistics.model.LocationRecord;
import com.vibego.logistics.repository.DriverRepository;
import com.vibego.logistics.repository.LocationRepository;
import com.vibego.logistics.repository.UserRepository;
import com.vibego.logistics.repository.VehicleDriverRepository;
import com.vibego.logistics.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LocationService {

    private final LocationRepository locationRepository;

    private final UserRepository userRepository;

    private final DriverRepository driverRepository;

    private final WebSocketNotificationService wsNotificationService;

    private final VehicleRepository vehicleRepository;

    private final VehicleDriverRepository vehicleDriverRepository;

    @Transactional
    public LocationDto recordLocation(LocationDto request) {
        if (request.getUserId() == null && request.getDriverId() == null) {
            throw new RuntimeException("Either userId or driverId is required");
        }
        LocationRecord record = LocationRecord.builder()
                .userId(request.getUserId())
                .driverId(request.getDriverId())
                .vehicleId(request.getVehicleId())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .active(request.getActive() != null ? request.getActive() : true)
                .build();
        LocationRecord saved = locationRepository.save(record);
        syncUserLocation(saved);
        log.info("Recorded location for user {} driver {}", saved.getUserId(), saved.getDriverId());
        return mapToDto(saved);
    }

    private void syncUserLocation(LocationRecord record) {
        if (record.getUserId() != null) {
            userRepository.findById(record.getUserId()).ifPresent(user -> {
                if (locationChanged(user.getCurrentLatitude(), user.getCurrentLongitude(), record.getLatitude(), record.getLongitude())) {
                    user.setCurrentLatitude(record.getLatitude());
                    user.setCurrentLongitude(record.getLongitude());
                    user.setLocationUpdatedAt(record.getCreatedAt());
                    userRepository.save(user);
                    wsNotificationService.notifyUserLocationUpdate(user.getUsername(), record);
                }
            });
        }
        if (record.getDriverId() != null) {
            driverRepository.findById(record.getDriverId()).ifPresent(driver -> {
                if (driver.getUser() != null) {
                    userRepository.findById(driver.getUser().getId()).ifPresent(user -> {
                        if (locationChanged(user.getCurrentLatitude(), user.getCurrentLongitude(), record.getLatitude(), record.getLongitude())) {
                            user.setCurrentLatitude(record.getLatitude());
                            user.setCurrentLongitude(record.getLongitude());
                            user.setLocationUpdatedAt(record.getCreatedAt());
                            userRepository.save(user);
                            wsNotificationService.notifyUserLocationUpdate(user.getUsername(), record);
                        }
                    });
                }
                syncVehicleLocation(record, driver);
            });
        }
    }

    private void syncVehicleLocation(LocationRecord record, DriverProfile driver) {
        Long selectedVehicleId = resolveVehicleId(record, driver);
        if (selectedVehicleId != null) {
            vehicleRepository.findById(selectedVehicleId).ifPresent(vehicle -> {
                if (locationChanged(vehicle.getCurrentLatitude(), vehicle.getCurrentLongitude(), record.getLatitude(), record.getLongitude())) {
                    vehicle.setCurrentLatitude(record.getLatitude());
                    vehicle.setCurrentLongitude(record.getLongitude());
                    vehicle.setLocationUpdatedAt(record.getCreatedAt());
                    vehicleRepository.save(vehicle);
                }
            });
            return;
        }
        vehicleDriverRepository.findAll().stream()
                .filter(vd -> vd.getDriverId().equals(driver.getId()))
                .forEach(vd -> vehicleRepository.findById(vd.getVehicleId()).ifPresent(vehicle -> {
                    if (locationChanged(vehicle.getCurrentLatitude(), vehicle.getCurrentLongitude(), record.getLatitude(), record.getLongitude())) {
                        vehicle.setCurrentLatitude(record.getLatitude());
                        vehicle.setCurrentLongitude(record.getLongitude());
                        vehicle.setLocationUpdatedAt(record.getCreatedAt());
                        vehicleRepository.save(vehicle);
                    }
                }));
    }

    private Long resolveVehicleId(LocationRecord record, DriverProfile driver) {
        if (record.getVehicleId() != null) {
            return record.getVehicleId();
        }
        if (driver.getActiveVehicleId() != null) {
            return driver.getActiveVehicleId();
        }
        return null;
    }

    private boolean locationChanged(Double currentLat, Double currentLng, Double newLat, Double newLng) {
        if (currentLat == null || currentLng == null) {
            return true;
        }
        return Double.compare(currentLat, newLat) != 0 || Double.compare(currentLng, newLng) != 0;
    }

    @Transactional(readOnly = true)
    public LocationDto getLatestForUser(Long userId) {
        return locationRepository.findTopByUserIdOrderByCreatedAtDesc(userId)
                .map(this::mapToDto)
                .orElseThrow(() -> new RuntimeException("Location not found"));
    }

    @Transactional(readOnly = true)
    public LocationDto getLatestForDriver(Long driverId) {
        return locationRepository.findTopByDriverIdOrderByCreatedAtDesc(driverId)
                .map(this::mapToDto)
                .orElseThrow(() -> new RuntimeException("Location not found"));
    }

    @Transactional(readOnly = true)
    public List<LocationDto> getHistoryForUser(Long userId) {
        return locationRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<LocationDto> getHistoryForDriver(Long driverId) {
        return locationRepository.findByDriverIdOrderByCreatedAtDesc(driverId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private LocationDto mapToDto(LocationRecord record) {
        return LocationDto.builder()
                .id(record.getId())
                .userId(record.getUserId())
                .driverId(record.getDriverId())
                .vehicleId(record.getVehicleId())
                .latitude(record.getLatitude())
                .longitude(record.getLongitude())
                .active(record.getActive())
                .recordedAt(record.getCreatedAt())
                .build();
    }
}
