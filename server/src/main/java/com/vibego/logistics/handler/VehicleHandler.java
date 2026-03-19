package com.vibego.logistics.handler;

import com.vibego.logistics.dto.ApiResponse;
import com.vibego.logistics.model.Vehicle;
import com.vibego.logistics.repository.VehicleRepository;
import jakarta.validation.Validator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import static org.springframework.web.reactive.function.server.ServerResponse.badRequest;
import static org.springframework.web.reactive.function.server.ServerResponse.ok;

/**
 * Handler for vehicle-related functional endpoints.
 */
@Component
@Slf4j
public class VehicleHandler extends BaseHandler {

    private final VehicleRepository vehicleRepository;

    public VehicleHandler(Validator validator, VehicleRepository vehicleRepository) {
        super(validator);
        this.vehicleRepository = vehicleRepository;
    }

    public Mono<ServerResponse> createVehicle(ServerRequest request) {
        log.info("[CREATE_VEHICLE] Processing vehicle creation from {}", request.remoteAddress());
        return request.bodyToMono(Vehicle.class)
                .flatMap(vehicle -> {
                    if (vehicle == null) {
                        log.warn("[CREATE_VEHICLE] Request body is null");
                        return Mono.error(new IllegalArgumentException("Request body is required"));
                    }
                    if (vehicle.getName() == null || vehicle.getName().isBlank()) {
                        log.warn("[CREATE_VEHICLE] Vehicle name is missing");
                        return Mono.error(new IllegalArgumentException("Vehicle name is required"));
                    }
                    log.debug("[CREATE_VEHICLE] Creating vehicle with name: {}", vehicle.getName());
                    return vehicleRepository.save(vehicle);
                })
                .flatMap(vehicle -> {
                    log.info("[CREATE_VEHICLE] Successfully created vehicle ID: {} with name: {}", vehicle.getId(), vehicle.getName());
                    return ok().bodyValue(ApiResponse.success("Vehicle created", vehicle));
                })
                .onErrorResume(e -> {
                    log.warn("[CREATE_VEHICLE] Failed to create vehicle: {}", e.getMessage());
                    return badRequest().bodyValue(ApiResponse.failure(e.getMessage(), null));
                });
    }

    public Mono<ServerResponse> getVehicle(ServerRequest request) {
        String id = request.pathVariable("id");
        log.info("[GET_VEHICLE] Fetching vehicle ID: {}", id);
        return vehicleRepository.findById(id)
                .flatMap(vehicle -> {
                    log.debug("[GET_VEHICLE] Retrieved vehicle ID: {} with name: {}", id, vehicle.getName());
                    return ok().bodyValue(ApiResponse.success("Vehicle retrieved", vehicle));
                })
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("[GET_VEHICLE] Vehicle not found: {}", id);
                    return ServerResponse.notFound().build();
                }));
    }

    public Mono<ServerResponse> getAllVehicles(ServerRequest request) {
        log.info("[GET_ALL_VEHICLES] Fetching all vehicles");
        return vehicleRepository.findAll()
                .collectList()
                .flatMap(vehicles -> {
                    log.info("[GET_ALL_VEHICLES] Retrieved {} vehicles", vehicles.size());
                    return ok().bodyValue(ApiResponse.success("Vehicles retrieved", vehicles));
                });
    }
}