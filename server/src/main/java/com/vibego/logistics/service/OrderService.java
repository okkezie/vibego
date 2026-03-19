package com.vibego.logistics.service;

import com.vibego.logistics.dto.OrderDto;
import com.vibego.logistics.enums.OrderStatus;
import com.vibego.logistics.enums.RequestStatus;
import com.vibego.logistics.event.OrderCancellationEvent;
import com.vibego.logistics.model.Order;
import com.vibego.logistics.model.Request;
import com.vibego.logistics.repository.OrderRepository;
import com.vibego.logistics.repository.RequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final RequestRepository requestRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final WebSocketNotificationService wsNotificationService;

    public Mono<OrderDto> createOrder(OrderDto orderDto) {
        log.info("Creating order for request ID: {}", orderDto.getRequestId());
        Order order = mapToEntity(orderDto);
        return orderRepository.save(order)
                .flatMap(saved -> {
                    log.info("Created order ID: {} with status: {}", saved.getId(), saved.getStatus());
                    return Mono.just(mapToDto(saved));
                });
    }

    public Mono<OrderDto> updateOrderStatus(String id, OrderStatus status) {
        log.info("Updating status for order ID: {} to {}", id, status);
        return orderRepository.findById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("Order not found")))
                .flatMap(order -> {
                    order.setStatus(status);
                    // If status is RECEIVED, automatically set to COMPLETED
                    if (status == OrderStatus.RECEIVED) {
                        order.setStatus(OrderStatus.COMPLETED);
                        log.info("Order ID: {} marked as RECEIVED, auto-completing", id);
                    }
                    return orderRepository.save(order);
                })
                .flatMap(saved -> {
                    // WS: notify the customer about order update
                    return requestRepository.findById(saved.getRequestId())
                            .flatMap(request -> {
                                wsNotificationService.notifyRequestUpdate(
                                        request.getUserId(), request.getId(),
                                        saved.getStatus().name(),
                                        "Your order #" + id + " is now " + saved.getStatus());
                                return Mono.just(mapToDto(saved));
                            })
                            .defaultIfEmpty(mapToDto(saved));
                });
    }

    public Mono<OrderDto> cancelOrder(String orderId) {
        log.info("Received cancel request for order ID: {}", orderId);
        return orderRepository.findById(orderId)
                .switchIfEmpty(Mono.error(new RuntimeException("Order not found")))
                .flatMap(order -> {
                    order.setStatus(OrderStatus.CANCELLED);
                    return orderRepository.save(order);
                })
                .flatMap(saved -> {
                    eventPublisher.publishEvent(new OrderCancellationEvent(this, orderId));
                    log.info("Published cancellation event for order ID: {}", orderId);
                    return Mono.just(mapToDto(saved));
                });
    }

    public Flux<OrderDto> getOrdersByDriver(String driverId) {
        log.info("Fetching orders for driver: {}", driverId);
        return orderRepository.findByDriverId(driverId)
                .map(this::mapToDto)
                .doOnComplete(() -> log.info("Fetched orders for driver: {}", driverId));
    }

    public Mono<OrderDto> getOrderById(String id) {
        log.info("Fetching order details for ID: {}", id);
        return orderRepository.findById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("Order not found")))
                .map(this::mapToDto)
                .doOnNext(o -> log.info("Returning details for order ID: {}", id));
    }

    public Mono<Void> processOrderCancellation(String orderId) {
        log.info("Processing async cancellation for order ID: {}", orderId);
        return orderRepository.findById(orderId)
                .switchIfEmpty(Mono.error(new RuntimeException("Order not found for cancellation")))
                .flatMap(order -> requestRepository.findById(order.getRequestId())
                        .flatMap(request -> {
                            request.setStatus(RequestStatus.CANCELLED);
                            request.setOrderId(null);
                            return requestRepository.save(request)
                                    .doOnSuccess(r -> {
                                        log.info("Updated request status to CANCELLED for cancelled order {}", orderId);
                                        wsNotificationService.notifyRequestUpdate(
                                                request.getUserId(), request.getId(),
                                                RequestStatus.CANCELLED.name(),
                                                "Your request #" + request.getId() + " has been cancelled (order #" + orderId + " was cancelled)");
                                    });
                        })
                        .then())
                .doOnSuccess(v -> log.info("Completed async cancellation processing for order ID: {}", orderId));
    }

    private Order mapToEntity(OrderDto dto) {
        Order entity = new Order();
        entity.setRequestId(dto.getRequestId());
        entity.setVehicleId(dto.getVehicleId());
        entity.setDriverId(dto.getDriverId());
        entity.setStatus(dto.getStatus() != null ? dto.getStatus() : OrderStatus.PENDING);
        return entity;
    }

    private OrderDto mapToDto(Order entity) {
        OrderDto dto = new OrderDto();
        dto.setId(entity.getId());
        dto.setRequestId(entity.getRequestId());
        dto.setVehicleId(entity.getVehicleId());
        dto.setDriverId(entity.getDriverId());
        dto.setStatus(entity.getStatus());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        return dto;
    }
}

