package com.vibego.logistics.service;

import com.vibego.logistics.dto.OrderDto;
import com.vibego.logistics.enums.OrderStatus;
import com.vibego.logistics.enums.RequestStatus;
import com.vibego.logistics.event.OrderCancellationEvent;
import com.vibego.logistics.model.DriverProfile;
import com.vibego.logistics.model.Order;
import com.vibego.logistics.model.Request;
import com.vibego.logistics.model.User;
import com.vibego.logistics.repository.DriverRepository;
import com.vibego.logistics.repository.OrderRepository;
import com.vibego.logistics.repository.RequestRepository;
import com.vibego.logistics.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;

    private final RequestRepository requestRepository;

    private final ApplicationEventPublisher eventPublisher;

    private final WebSocketNotificationService wsNotificationService;

    private final DriverRepository driverRepository;

    private final UserRepository userRepository;

    @Transactional
    public OrderDto createOrder(OrderDto orderDto) {
        log.info("Creating order for request ID: {}", orderDto.getRequestId());
        Order order = mapToEntity(orderDto);
        Order saved = orderRepository.save(order);
        // Update request if needed
        updateRequestWithOrder(saved);
        log.info("Created order ID: {} with status: {}", saved.getId(), saved.getStatus());
        return mapToDto(saved);
    }

    @Transactional
    public OrderDto updateOrderStatus(Long id, OrderStatus status) {
        log.info("Updating status for order ID: {} to {}", id, status);
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        
        order.setStatus(status);

        // If status is RECEIVED, automatically set to COMPLETED
        if (status == OrderStatus.RECEIVED) {
            order.setStatus(OrderStatus.COMPLETED);
            log.info("Order ID: {} marked as RECEIVED, auto-completing", id);
        }

        Order saved = orderRepository.save(order);

        // WS: notify the driver about order update
        String driverUsername = resolveDriverUsername(saved.getDriverId());
        if (driverUsername != null) {
            wsNotificationService.notifyOrderUpdate(
                    driverUsername, id,
                    saved.getStatus().name(),
                    "Order #" + id + " is now " + saved.getStatus());
        }

        // WS: notify the customer about order update
        Optional<Request> requestOpt = requestRepository.findById(saved.getRequestId());
        if (requestOpt.isPresent()) {
            Request request = requestOpt.get();
            wsNotificationService.notifyRequestUpdate(
                    request.getUserId(), request.getId(),
                    saved.getStatus().name(),
                    "Your order #" + id + " is now " + saved.getStatus());
        }

        return mapToDto(saved);
    }

    @Transactional
    public OrderDto cancelOrder(Long orderId) {
        log.info("Received cancel request for order ID: {}", orderId);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus(OrderStatus.CANCELLED);
        Order saved = orderRepository.save(order);

        // WS: notify the driver about order cancellation
        String driverUsername = resolveDriverUsername(saved.getDriverId());
        if (driverUsername != null) {
            wsNotificationService.notifyOrderUpdate(
                    driverUsername, orderId,
                    OrderStatus.CANCELLED.name(),
                    "Order #" + orderId + " has been cancelled");
        }

        eventPublisher.publishEvent(new OrderCancellationEvent(this, orderId));
        log.info("Published cancellation event for order ID: {}", orderId);
        return mapToDto(saved);
    }

    private void updateRequestWithOrder(Order order) {
        // Already handled in notification mostly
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

    public List<OrderDto> getOrdersByDriver(Long driverId) {
        log.info("Fetching orders for driver: {}", driverId);
        List<Order> orders = orderRepository.findByDriverId(driverId);
        log.info("Found {} orders for driver: {}", orders.size(), driverId);
        return orders.stream().map(this::mapToDto).collect(Collectors.toList());
    }

    public OrderDto getOrderById(Long id) {
        log.info("Fetching order details for ID: {}", id);
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        log.info("Returning details for order ID: {}", id);
        return mapToDto(order);
    }

    @Async
    @Transactional
    public void processOrderCancellation(Long orderId) {
        log.info("Processing async cancellation for order ID: {}", orderId);
        // Load order to get associated requestId
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found for cancellation"));
        Long requestId = order.getRequestId();
        // Update associated request
        Optional<Request> requestOpt = requestRepository.findById(requestId);
        if (requestOpt.isPresent()) {
            Request request = requestOpt.get();
            request.setStatus(RequestStatus.CANCELLED);
            request.setOrderId(null); // or keep for history
            requestRepository.save(request);
            log.info("Updated request status to CANCELLED for cancelled order {}", orderId);

            // WS: notify the customer that their request was cancelled
            wsNotificationService.notifyRequestUpdate(
                    request.getUserId(), requestId,
                    RequestStatus.CANCELLED.name(),
                    "Your request #" + requestId + " has been cancelled (order #" + orderId + " was cancelled)");
        } else {
            log.warn("No associated request found for cancelled order {}", orderId);
        }
        log.info("Completed async cancellation processing for order ID: {}", orderId);
    }

    /**
     * Resolve a driver profile ID to the associated username.
     */
    private String resolveDriverUsername(Long driverProfileId) {
        return driverRepository.findById(driverProfileId)
                .filter(d -> d.getUser() != null)
                .map(d -> d.getUser().getUsername())
                .orElse(null);
    }
}

