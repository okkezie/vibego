package com.vibego.logistics.controller;

import com.vibego.logistics.dto.ApiResponse;
import com.vibego.logistics.model.Vehicle;
import com.vibego.logistics.repository.VehicleRepository;
import com.vibego.logistics.security.Permission;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
@RequiredArgsConstructor
@Slf4j
public class VehicleController {

    private final VehicleRepository vehicleRepository;

    @PostMapping
    @PreAuthorize("hasAuthority('" + Permission.VEHICLE_WRITE + "') or hasAuthority('" + Permission.ADMIN_ACCESS + "')")
    public ResponseEntity<ApiResponse<Vehicle>> createVehicle(@Valid @RequestBody Vehicle vehicle) {
        log.info("Received request to create vehicle: {}", vehicle.getName());
        Vehicle saved = vehicleRepository.save(vehicle);
        log.info("Successfully created vehicle ID: {}", saved.getId());
        return ResponseEntity.ok(ApiResponse.success("Vehicle created", saved));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('" + Permission.VEHICLE_READ + "')")
    public ResponseEntity<ApiResponse<Vehicle>> getVehicle(@PathVariable Long id) {
        log.info("Received request for vehicle details ID: {}", id);
        Vehicle vehicle = vehicleRepository.findById(id).orElseThrow();
        log.info("Returning details for vehicle ID: {}", id);
        return ResponseEntity.ok(ApiResponse.success("Vehicle retrieved", vehicle));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('" + Permission.VEHICLE_READ + "') or hasAuthority('" + Permission.ADMIN_ACCESS + "')")
    public ResponseEntity<ApiResponse<List<Vehicle>>> getAllVehicles() {
        log.info("Received request for all vehicles");
        List<Vehicle> vehicles = vehicleRepository.findAll();
        log.info("Returning {} vehicles", vehicles.size());
        return ResponseEntity.ok(ApiResponse.success("Vehicles retrieved", vehicles));
    }
}

