package com.vibego.logistics.repository;

import com.vibego.logistics.model.Request;
import com.vibego.logistics.enums.RequestStatus;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

@Repository
public interface RequestRepository extends ReactiveMongoRepository<Request, String> {
    Flux<Request> findByStatus(RequestStatus status);
    Flux<Request> findByUserId(String userId);
}
