package com.vibego.logistics.repository;

import com.vibego.logistics.model.Notification;
import com.vibego.logistics.enums.NotificationStatus;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

@Repository
public interface NotificationRepository extends ReactiveMongoRepository<Notification, String> {
    Flux<Notification> findByDriverIdAndStatus(String driverId, NotificationStatus status);
    Flux<Notification> findByDriverId(String driverId);
    Flux<Notification> findByRequestId(String requestId);
}
