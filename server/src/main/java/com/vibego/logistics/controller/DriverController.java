package com.vibego.logistics.controller;

import com.vibego.logistics.dto.ApiResponse;
import com.vibego.logistics.model.DriverProfile;
import com.vibego.logistics.repository.DriverRepository;
import com.vibego.logistics.security.Permission;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/drivers")
@RequiredArgsConstructor
@Slf4j
public class DriverController {

    private final DriverRepository driverRepository;

    @PostMapping
    @PreAuthorize("hasAuthority('" + Permission.DRIVER_WRITE + "') or hasAuthority('" + Permission.ADMIN_ACCESS + "')")
    public ResponseEntity<ApiResponse<DriverProfile>> createDriver(@Valid @RequestBody DriverProfile driver) {
        log.info("Received request to create driver: {}", driver.getName());
        DriverProfile saved = driverRepository.save(driver);
        return ResponseEntity.ok(ApiResponse.success("Driver created", saved));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('" + Permission.DRIVER_READ + "')")
    public ResponseEntity<ApiResponse<DriverProfile>> getDriver(@PathVariable Long id) {
        log.info("Received request for driver details ID: {}", id);
        DriverProfile driver = driverRepository.findById(id).orElseThrow();
        return ResponseEntity.ok(ApiResponse.success("Driver retrieved", driver));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('" + Permission.DRIVER_READ + "') or hasAuthority('" + Permission.ADMIN_ACCESS + "')")
    public ResponseEntity<ApiResponse<List<DriverProfile>>> getAllDrivers() {
        log.info("Received request for all drivers");
        List<DriverProfile> drivers = driverRepository.findAll();
        log.info("Returning {} drivers", drivers.size());
        return ResponseEntity.ok(ApiResponse.success("Drivers retrieved", drivers));
    }
}

