package com.vibego.logistics.repository;

import com.vibego.logistics.model.Order;
import com.vibego.logistics.enums.OrderStatus;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

@Repository
public interface OrderRepository extends ReactiveMongoRepository<Order, String> {
    Flux<Order> findByRequestId(String requestId);
    Flux<Order> findByDriverIdAndStatus(String driverId, OrderStatus status);
    Flux<Order> findByDriverId(String driverId);
}
