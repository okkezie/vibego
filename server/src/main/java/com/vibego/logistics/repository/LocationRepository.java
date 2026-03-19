package com.vibego.logistics.repository;

import com.vibego.logistics.model.LocationRecord;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface LocationRepository extends ReactiveMongoRepository<LocationRecord, String> {
    Mono<LocationRecord> findFirstByUserIdOrderByCreatedAtDesc(String userId);

    Mono<LocationRecord> findFirstByDriverIdOrderByCreatedAtDesc(String driverId);

    Flux<LocationRecord> findByUserIdOrderByCreatedAtDesc(String userId);

    Flux<LocationRecord> findByDriverIdOrderByCreatedAtDesc(String driverId);
}
