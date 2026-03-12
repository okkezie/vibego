package com.vibego.logistics.controller;

import com.vibego.logistics.dto.ApiResponse;
import com.vibego.logistics.dto.OrderDto;
import com.vibego.logistics.security.Permission;
import com.vibego.logistics.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @PreAuthorize("hasAuthority('" + Permission.ORDER_WRITE + "')")
    public ResponseEntity<ApiResponse<OrderDto>> createOrder(@Valid @RequestBody OrderDto orderDto) {
        log.info("Received request to create order for request ID: {}", orderDto.getRequestId());
        OrderDto created = orderService.createOrder(orderDto);
        log.info("Successfully created order ID: {} with status: {}", created.getId(), created.getStatus());
        return ResponseEntity.ok(ApiResponse.success("Order created", created));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('" + Permission.ORDER_READ + "')")
    public ResponseEntity<ApiResponse<OrderDto>> getOrder(@PathVariable Long id) {
        log.info("Received request for order details ID: {}", id);
        OrderDto dto = orderService.getOrderById(id);
        log.info("Returning details for order ID: {}", id);
        return ResponseEntity.ok(ApiResponse.success("Order retrieved", dto));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAuthority('" + Permission.ORDER_CANCEL + "')")
    public ResponseEntity<ApiResponse<OrderDto>> cancelOrder(@PathVariable Long id) {
        log.info("Received cancel request for order ID: {}", id);
        OrderDto cancelled = orderService.cancelOrder(id);
        log.info("Cancelled order ID: {}", id);
        return ResponseEntity.ok(ApiResponse.success("Order cancelled", cancelled));
    }

    @PostMapping("/{id}/status")
    @PreAuthorize("hasAuthority('" + Permission.ORDER_WRITE + "')")
    public ResponseEntity<ApiResponse<OrderDto>> updateOrderStatus(@PathVariable Long id, @RequestParam com.vibego.logistics.enums.OrderStatus status) {
        log.info("Received request to update status of order ID: {} to {}", id, status);
        OrderDto updated = orderService.updateOrderStatus(id, status);
        log.info("Updated status of order ID: {} to {}", id, updated.getStatus());
        return ResponseEntity.ok(ApiResponse.success("Order status updated", updated));
    }

    @GetMapping("/driver/{driverId}")
    @PreAuthorize("hasAuthority('" + Permission.ORDER_READ + "')")
    public ResponseEntity<ApiResponse<List<OrderDto>>> getDriverOrders(@PathVariable Long driverId) {
        log.info("Received request for orders of driver: {}", driverId);
        List<OrderDto> orders = orderService.getOrdersByDriver(driverId);
        log.info("Returning {} orders for driver: {}", orders.size(), driverId);
        return ResponseEntity.ok(ApiResponse.success("Driver orders", orders));
    }
}

