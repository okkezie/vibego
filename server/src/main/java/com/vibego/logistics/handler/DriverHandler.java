package com.vibego.logistics.handler;

import com.vibego.logistics.dto.ApiResponse;
import com.vibego.logistics.model.DriverProfile;
import com.vibego.logistics.repository.DriverRepository;
import jakarta.validation.Validator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import static org.springframework.web.reactive.function.server.ServerResponse.badRequest;
import static org.springframework.web.reactive.function.server.ServerResponse.ok;

/**
 * Handler for driver-related functional endpoints.
 */
@Component
@Slf4j
public class DriverHandler extends BaseHandler {

    private final DriverRepository driverRepository;

    public DriverHandler(Validator validator, DriverRepository driverRepository) {
        super(validator);
        this.driverRepository = driverRepository;
    }

    public Mono<ServerResponse> createDriver(ServerRequest request) {
        log.info("[CREATE_DRIVER] Processing driver creation from {}", request.remoteAddress());
        return request.bodyToMono(DriverProfile.class)
                .flatMap(driver -> {
                    if (driver == null) {
                        log.warn("[CREATE_DRIVER] Request body is null");
                        return Mono.error(new IllegalArgumentException("Request body is required"));
                    }
                    if (driver.getName() == null || driver.getName().isBlank()) {
                        log.warn("[CREATE_DRIVER] Driver name is missing");
                        return Mono.error(new IllegalArgumentException("Driver name is required"));
                    }
                    log.debug("[CREATE_DRIVER] Creating driver with name: {}", driver.getName());
                    return driverRepository.save(driver);
                })
                .flatMap(driver -> {
                    log.info("[CREATE_DRIVER] Successfully created driver ID: {} with name: {}", driver.getId(), driver.getName());
                    return ok().bodyValue(ApiResponse.success("Driver created", driver));
                })
                .onErrorResume(e -> {
                    log.warn("[CREATE_DRIVER] Failed to create driver: {}", e.getMessage());
                    return badRequest().bodyValue(ApiResponse.failure(e.getMessage(), null));
                });
    }

    public Mono<ServerResponse> getDriver(ServerRequest request) {
        String id = request.pathVariable("id");
        log.info("[GET_DRIVER] Fetching driver ID: {}", id);
        return driverRepository.findById(id)
                .flatMap(driver -> {
                    log.debug("[GET_DRIVER] Retrieved driver ID: {} with name: {}", id, driver.getName());
                    return ok().bodyValue(ApiResponse.success("Driver retrieved", driver));
                })
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("[GET_DRIVER] Driver not found: {}", id);
                    return ServerResponse.notFound().build();
                }));
    }

    public Mono<ServerResponse> getAllDrivers(ServerRequest request) {
        log.info("[GET_ALL_DRIVERS] Fetching all drivers");
        return driverRepository.findAll()
                .collectList()
                .flatMap(drivers -> {
                    log.info("[GET_ALL_DRIVERS] Retrieved {} drivers", drivers.size());
                    return ok().bodyValue(ApiResponse.success("Drivers retrieved", drivers));
                });
    }
}