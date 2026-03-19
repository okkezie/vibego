package com.vibego.logistics.repository;

import com.vibego.logistics.enums.DriverStatus;
import com.vibego.logistics.model.VehicleDriver;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

@Repository
public interface VehicleDriverRepository extends ReactiveMongoRepository<VehicleDriver, String> {
    Flux<VehicleDriver> findByDriverIdAndStatus(String driverId, DriverStatus status);
    Flux<VehicleDriver> findByVehicleId(String vehicleId);
}
