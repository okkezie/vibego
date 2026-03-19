package com.vibego.logistics.service;

import com.vibego.logistics.dto.LocationDto;
import com.vibego.logistics.model.LocationRecord;
import com.vibego.logistics.repository.LocationRepository;
import com.vibego.logistics.repository.UserRepository;
import com.vibego.logistics.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Slf4j
public class LocationService {

    private final LocationRepository locationRepository;
    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final WebSocketNotificationService wsNotificationService;

    public Mono<LocationDto> recordLocation(LocationDto request) {
        if (request.getUserId() == null && request.getDriverId() == null) {
            return Mono.error(new RuntimeException("Either userId or driverId is required"));
        }
        LocationRecord record = LocationRecord.builder()
                .userId(request.getUserId())
                .driverId(request.getDriverId())
                .vehicleId(request.getVehicleId())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .active(request.getActive() != null ? request.getActive() : true)
                .build();
        return locationRepository.save(record)
                .flatMap(saved -> syncUserLocation(saved)
                        .thenReturn(mapToDto(saved)))
                .doOnNext(dto -> log.info("Recorded location for user {} driver {}", dto.getUserId(), dto.getDriverId()));
    }

    private Mono<Void> syncUserLocation(LocationRecord record) {
        Mono<Void> syncMono = Mono.empty();

        if (record.getUserId() != null) {
            syncMono = syncMono.then(userRepository.findById(record.getUserId())
                    .flatMap(user -> {
                        if (locationChanged(user.getCurrentLatitude(), user.getCurrentLongitude(), record.getLatitude(), record.getLongitude())) {
                            user.setCurrentLatitude(record.getLatitude());
                            user.setCurrentLongitude(record.getLongitude());
                            user.setLocationUpdatedAt(record.getCreatedAt());
                            return userRepository.save(user)
                                    .doOnSuccess(u -> wsNotificationService.notifyUserLocationUpdate(user.getUsername(), record));
                        }
                        return Mono.just(user);
                    })
                    .then());
        }

        return syncMono;
    }

    private boolean locationChanged(Double currentLat, Double currentLng, Double newLat, Double newLng) {
        if (currentLat == null || currentLng == null) {
            return true;
        }
        return Double.compare(currentLat, newLat) != 0 || Double.compare(currentLng, newLng) != 0;
    }

    public Mono<LocationDto> getLatestForUser(String userId) {
        return locationRepository.findFirstByUserIdOrderByCreatedAtDesc(userId)
                .switchIfEmpty(Mono.error(new RuntimeException("Location not found")))
                .map(this::mapToDto);
    }

    public Mono<LocationDto> getLatestForDriver(String driverId) {
        return locationRepository.findFirstByDriverIdOrderByCreatedAtDesc(driverId)
                .switchIfEmpty(Mono.error(new RuntimeException("Location not found")))
                .map(this::mapToDto);
    }

    public Flux<LocationDto> getHistoryForUser(String userId) {
        return locationRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .map(this::mapToDto);
    }

    public Flux<LocationDto> getHistoryForDriver(String driverId) {
        return locationRepository.findByDriverIdOrderByCreatedAtDesc(driverId)
                .map(this::mapToDto);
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
