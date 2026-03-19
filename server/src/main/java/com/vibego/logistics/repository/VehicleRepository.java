package com.vibego.logistics.repository;

import com.vibego.logistics.model.Vehicle;
import com.vibego.logistics.enums.VehicleStatus;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

@Repository
public interface VehicleRepository extends ReactiveMongoRepository<Vehicle, String> {
    Flux<Vehicle> findByStatus(VehicleStatus status);
    Flux<Vehicle> findByTypeAndStatus(String type, VehicleStatus status);
}
