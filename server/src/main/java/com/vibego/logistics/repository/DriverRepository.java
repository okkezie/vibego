package com.vibego.logistics.repository;

import com.vibego.logistics.model.DriverProfile;
import com.vibego.logistics.enums.DriverStatus;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface DriverRepository extends ReactiveMongoRepository<DriverProfile, String> {
    Flux<DriverProfile> findByStatus(DriverStatus status);
    Mono<DriverProfile> findByUserId(String userId);
}

