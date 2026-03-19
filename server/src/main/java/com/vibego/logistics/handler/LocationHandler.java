package com.vibego.logistics.handler;

import com.vibego.logistics.dto.ApiResponse;
import com.vibego.logistics.dto.LocationDto;
import com.vibego.logistics.service.LocationService;
import jakarta.validation.Validator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import static org.springframework.web.reactive.function.server.ServerResponse.badRequest;
import static org.springframework.web.reactive.function.server.ServerResponse.ok;

/**
 * Handler for location-related functional endpoints.
 */
@Component
@Slf4j
public class LocationHandler extends BaseHandler {

    private final LocationService locationService;

    public LocationHandler(Validator validator, LocationService locationService) {
        super(validator);
        this.locationService = locationService;
    }

    public Mono<ServerResponse> recordLocation(ServerRequest request) {
        log.info("[RECORD_LOCATION] Processing location update from {}", request.remoteAddress());
        return request.bodyToMono(LocationDto.class)
                .doOnNext(dto -> log.debug("[RECORD_LOCATION] Recording location for user: {}, driver: {}", 
                        dto.getUserId(), dto.getDriverId()))
                .flatMap(this::validate)
                .flatMap(locationService::recordLocation)
                .flatMap(location -> {
                    log.info("[RECORD_LOCATION] Successfully recorded location at ({}, {})", 
                            location.getLatitude(), location.getLongitude());
                    return ok().bodyValue(ApiResponse.success("Location recorded", location));
                })
                .onErrorResume(e -> {
                    log.warn("[RECORD_LOCATION] Failed to record location: {}", e.getMessage());
                    return badRequest().bodyValue(ApiResponse.failure(e.getMessage(), null));
                });
    }

    public Mono<ServerResponse> getLatestUserLocation(ServerRequest request) {
        String userId = request.pathVariable("userId");
        log.info("[GET_USER_LOCATION] Fetching latest location for user: {}", userId);
        return locationService.getLatestForUser(userId)
                .flatMap(location -> {
                    log.debug("[GET_USER_LOCATION] Retrieved location for user: {} at ({}, {})", 
                            userId, location.getLatitude(), location.getLongitude());
                    return ok().bodyValue(ApiResponse.success("Latest user location", location));
                })
                .onErrorResume(e -> {
                    log.warn("[GET_USER_LOCATION] Location not found for user: {}", userId);
                    return ServerResponse.notFound().build();
                });
    }

    public Mono<ServerResponse> getUserLocationHistory(ServerRequest request) {
        String userId = request.pathVariable("userId");
        log.info("[GET_USER_LOCATION_HISTORY] Fetching location history for user: {}", userId);
        return locationService.getHistoryForUser(userId)
                .collectList()
                .flatMap(history -> {
                    log.info("[GET_USER_LOCATION_HISTORY] Retrieved {} location records for user: {}", 
                            history.size(), userId);
                    return ok().bodyValue(ApiResponse.success("User location history", history));
                });
    }

    public Mono<ServerResponse> getLatestDriverLocation(ServerRequest request) {
        String driverId = request.pathVariable("driverId");
        log.info("[GET_DRIVER_LOCATION] Fetching latest location for driver: {}", driverId);
        return locationService.getLatestForDriver(driverId)
                .flatMap(location -> {
                    log.debug("[GET_DRIVER_LOCATION] Retrieved location for driver: {} at ({}, {})", 
                            driverId, location.getLatitude(), location.getLongitude());
                    return ok().bodyValue(ApiResponse.success("Latest driver location", location));
                })
                .onErrorResume(e -> {
                    log.warn("[GET_DRIVER_LOCATION] Location not found for driver: {}", driverId);
                    return ServerResponse.notFound().build();
                });
    }

    public Mono<ServerResponse> getDriverLocationHistory(ServerRequest request) {
        String driverId = request.pathVariable("driverId");
        log.info("[GET_DRIVER_LOCATION_HISTORY] Fetching location history for driver: {}", driverId);
        return locationService.getHistoryForDriver(driverId)
                .collectList()
                .flatMap(history -> {
                    log.info("[GET_DRIVER_LOCATION_HISTORY] Retrieved {} location records for driver: {}", 
                            history.size(), driverId);
                    return ok().bodyValue(ApiResponse.success("Driver location history", history));
                });
    }
}