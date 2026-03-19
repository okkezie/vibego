package com.vibego.logistics.handler;

import com.vibego.logistics.dto.ApiResponse;
import com.vibego.logistics.dto.OrderDto;
import com.vibego.logistics.enums.OrderStatus;
import com.vibego.logistics.service.OrderService;
import jakarta.validation.Validator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import static org.springframework.web.reactive.function.server.ServerResponse.badRequest;
import static org.springframework.web.reactive.function.server.ServerResponse.ok;

/**
 * Handler for order-related functional endpoints.
 */
@Component
@Slf4j
public class OrderHandler extends BaseHandler {

    private final OrderService orderService;

    public OrderHandler(Validator validator, OrderService orderService) {
        super(validator);
        this.orderService = orderService;
    }

    public Mono<ServerResponse> createOrder(ServerRequest request) {
        log.info("[CREATE_ORDER] Processing new order from {}", request.remoteAddress());
        return request.bodyToMono(OrderDto.class)
                .doOnNext(dto -> log.debug("[CREATE_ORDER] Creating order for request ID: {}", dto.getRequestId()))
                .flatMap(this::validate)
                .flatMap(orderService::createOrder)
                .flatMap(order -> {
                    log.info("[CREATE_ORDER] Successfully created order ID: {} for request: {}", order.getId(), order.getRequestId());
                    return ok().bodyValue(ApiResponse.success("Order created", order));
                })
                .onErrorResume(e -> {
                    log.warn("[CREATE_ORDER] Failed to create order: {}", e.getMessage());
                    return badRequest().bodyValue(ApiResponse.failure(e.getMessage(), null));
                });
    }

    public Mono<ServerResponse> getOrder(ServerRequest request) {
        String id = request.pathVariable("id");
        log.info("[GET_ORDER] Fetching order ID: {}", id);
        return orderService.getOrderById(id)
                .flatMap(order -> {
                    log.debug("[GET_ORDER] Retrieved order ID: {} with status: {}", id, order.getStatus());
                    return ok().bodyValue(ApiResponse.success("Order retrieved", order));
                })
                .onErrorResume(e -> {
                    log.warn("[GET_ORDER] Order not found: {}", id);
                    return ServerResponse.notFound().build();
                });
    }

    public Mono<ServerResponse> cancelOrder(ServerRequest request) {
        String id = request.pathVariable("id");
        log.info("[CANCEL_ORDER] Processing cancellation for order ID: {}", id);
        return orderService.cancelOrder(id)
                .flatMap(order -> {
                    log.info("[CANCEL_ORDER] Successfully cancelled order ID: {}", id);
                    return ok().bodyValue(ApiResponse.success("Order cancelled", order));
                })
                .onErrorResume(e -> {
                    log.warn("[CANCEL_ORDER] Failed to cancel order ID: {} - {}", id, e.getMessage());
                    return badRequest().bodyValue(ApiResponse.failure(e.getMessage(), null));
                });
    }

    public Mono<ServerResponse> updateOrderStatus(ServerRequest request) {
        String id = request.pathVariable("id");
        log.info("[UPDATE_ORDER] Updating status for order ID: {}", id);
        return validateRequiredParam(request, "status")
                .flatMap(statusStr -> {
                    try {
                        OrderStatus status = OrderStatus.valueOf(statusStr);
                        log.debug("[UPDATE_ORDER] Setting status to: {} for order ID: {}", status, id);
                        return orderService.updateOrderStatus(id, status)
                                .flatMap(order -> {
                                    log.info("[UPDATE_ORDER] Updated order ID: {} to status: {}", id, status);
                                    return ok().bodyValue(ApiResponse.success("Order status updated", order));
                                });
                    } catch (IllegalArgumentException e) {
                        log.warn("[UPDATE_ORDER] Invalid status value: {}", statusStr);
                        return Mono.error(new IllegalArgumentException("Invalid status: " + statusStr + 
                                ". Valid values: " + java.util.Arrays.toString(OrderStatus.values())));
                    }
                })
                .onErrorResume(e -> {
                    log.warn("[UPDATE_ORDER] Failed to update order ID: {} - {}", id, e.getMessage());
                    return badRequest().bodyValue(ApiResponse.failure(e.getMessage(), null));
                });
    }

    public Mono<ServerResponse> getDriverOrders(ServerRequest request) {
        String driverId = request.pathVariable("driverId");
        log.info("[GET_DRIVER_ORDERS] Fetching orders for driver: {}", driverId);
        return orderService.getOrdersByDriver(driverId)
                .collectList()
                .flatMap(orders -> {
                    log.info("[GET_DRIVER_ORDERS] Retrieved {} orders for driver: {}", orders.size(), driverId);
                    return ok().bodyValue(ApiResponse.success("Driver orders", orders));
                });
    }
}