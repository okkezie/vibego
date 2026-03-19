package com.vibego.logistics.repository;

import com.vibego.logistics.model.Driver;
import com.vibego.logistics.enums.DriverStatus;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface DriverDocumentRepository extends ReactiveMongoRepository<Driver, String> {
    Flux<Driver> findByStatus(DriverStatus status);
    Mono<Driver> findByUserId(String userId);
}