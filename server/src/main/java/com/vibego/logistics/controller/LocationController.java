package com.vibego.logistics.controller;

import com.vibego.logistics.dto.ApiResponse;
import com.vibego.logistics.dto.LocationDto;
import com.vibego.logistics.security.Permission;
import com.vibego.logistics.service.LocationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/locations")
@RequiredArgsConstructor
@Slf4j
@Validated
public class LocationController {

    private final LocationService locationService;

    @PostMapping
    @PreAuthorize("hasAuthority('" + Permission.LOCATION_WRITE + "')")
    public ResponseEntity<ApiResponse<LocationDto>> recordLocation(@Valid @RequestBody LocationDto request) {
        log.info("Received location update user {} driver {}", request.getUserId(), request.getDriverId());
        LocationDto saved = locationService.recordLocation(request);
        return ResponseEntity.ok(ApiResponse.success("Location recorded", saved));
    }

    @GetMapping("/users/{userId}/latest")
    @PreAuthorize("hasAuthority('" + Permission.LOCATION_READ + "')")
    public ResponseEntity<ApiResponse<LocationDto>> getLatestUserLocation(@PathVariable @Positive Long userId) {
        LocationDto location = locationService.getLatestForUser(userId);
        return ResponseEntity.ok(ApiResponse.success("Latest user location", location));
    }

    @GetMapping("/users/{userId}/history")
    @PreAuthorize("hasAuthority('" + Permission.LOCATION_READ + "') or hasAuthority('" + Permission.ADMIN_ACCESS + "')")
    public ResponseEntity<ApiResponse<List<LocationDto>>> getUserLocationHistory(@PathVariable @Positive Long userId) {
        List<LocationDto> history = locationService.getHistoryForUser(userId);
        return ResponseEntity.ok(ApiResponse.success("User location history", history));
    }

    @GetMapping("/drivers/{driverId}/latest")
    @PreAuthorize("hasAuthority('" + Permission.LOCATION_READ + "')")
    public ResponseEntity<ApiResponse<LocationDto>> getLatestDriverLocation(@PathVariable @Positive Long driverId) {
        LocationDto location = locationService.getLatestForDriver(driverId);
        return ResponseEntity.ok(ApiResponse.success("Latest driver location", location));
    }

    @GetMapping("/drivers/{driverId}/history")
    @PreAuthorize("hasAuthority('" + Permission.LOCATION_READ + "') or hasAuthority('" + Permission.ADMIN_ACCESS + "')")
    public ResponseEntity<ApiResponse<List<LocationDto>>> getDriverLocationHistory(@PathVariable @Positive Long driverId) {
        List<LocationDto> history = locationService.getHistoryForDriver(driverId);
        return ResponseEntity.ok(ApiResponse.success("Driver location history", history));
    }
}

