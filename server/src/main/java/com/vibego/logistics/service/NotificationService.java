package com.vibego.logistics.service;

import com.vibego.logistics.dto.NotificationDto;
import com.vibego.logistics.enums.NotificationStatus;
import com.vibego.logistics.enums.OrderStatus;
import com.vibego.logistics.enums.RequestStatus;
import com.vibego.logistics.event.NotificationResponseEvent;
import com.vibego.logistics.model.Notification;
import com.vibego.logistics.model.Order;
import com.vibego.logistics.model.Request;
import com.vibego.logistics.repository.NotificationRepository;
import com.vibego.logistics.repository.OrderRepository;
import com.vibego.logistics.repository.RequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final RequestRepository requestRepository;
    private final OrderRepository orderRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final WebSocketNotificationService wsNotificationService;

    public Flux<NotificationDto> getDriverNotifications(String driverId) {
        log.info("Fetching notifications for driver: {}", driverId);
        return notificationRepository.findByDriverId(driverId)
                .doOnComplete(() -> log.info("Fetched notifications for driver {}", driverId))
                .map(this::mapToDto);
    }

    public Mono<NotificationDto> respondToNotification(String notificationId, boolean accept, String driverId) {
        log.info("Responding to notification {} from driver {} (accept: {})", notificationId, driverId, accept);
        return notificationRepository.findById(notificationId)
                .switchIfEmpty(Mono.error(new RuntimeException("Notification not found")))
                .flatMap(notification -> {
                    if (!notification.getDriverId().equals(driverId)) {
                        log.error("Unauthorized access attempt by driver {} to notification {}", driverId, notificationId);
                        return Mono.error(new RuntimeException("Unauthorized"));
                    }

                    if (accept) {
                        notification.setStatus(NotificationStatus.ACCEPTED);
                    } else {
                        notification.setStatus(NotificationStatus.DECLINED);
                    }
                    return notificationRepository.save(notification);
                })
                .flatMap(saved -> {
                    eventPublisher.publishEvent(new NotificationResponseEvent(this, notificationId, accept, driverId, saved.getRequestId()));
                    log.info("Published response event for notification {} (accept: {})", notificationId, accept);
                    return Mono.just(mapToDto(saved));
                });
    }

    private Mono<Void> createOrderForRequest(String requestId, String driverId, String vehicleId) {
        Order order = new Order();
        order.setRequestId(requestId);
        order.setDriverId(driverId);
        order.setVehicleId(vehicleId);
        order.setStatus(OrderStatus.ACCEPTED);

        return orderRepository.save(order)
                .flatMap(savedOrder -> requestRepository.findById(requestId)
                        .flatMap(request -> {
                            request.setOrderId(savedOrder.getId());
                            request.setStatus(RequestStatus.ORDER_CREATED);
                            request.setDriversAccepted(request.getDriversAccepted() + 1);
                            return requestRepository.save(request)
                                    .doOnSuccess(r -> {
                                        log.info("Updated request {} with order and status ORDER_CREATED", requestId);
                                        wsNotificationService.notifyRequestUpdate(
                                                request.getUserId(), requestId,
                                                RequestStatus.ORDER_CREATED.name(),
                                                "A driver accepted your request #" + requestId + " — order #" + savedOrder.getId() + " created");
                                        wsNotificationService.broadcastRequestUpdate(
                                                requestId,
                                                RequestStatus.ORDER_CREATED.name(),
                                                "Request #" + requestId + " accepted — order #" + savedOrder.getId() + " created");
                                    });
                        })
                        .then());
    }

    private NotificationDto mapToDto(Notification entity) {
        NotificationDto dto = new NotificationDto();
        dto.setId(entity.getId());
        dto.setDriverId(entity.getDriverId());
        dto.setRequestId(entity.getRequestId());
        dto.setMessage(entity.getMessage());
        dto.setType(entity.getType());
        dto.setStatus(entity.getStatus());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setExpiresAt(entity.getExpiresAt());
        return dto;
    }

    public Mono<Void> processNotificationResponse(String notificationId, boolean accept, String driverId, String requestId) {
        log.info("Processing async notification response for ID {} (accept: {}, driver: {}, request: {})", notificationId, accept, driverId, requestId);
        if (accept) {
            // Simplified - vehicle selection logic would go here
            return createOrderForRequest(requestId, driverId, null)
                    .doOnSuccess(v -> log.info("Completed async processing for notification response {}", notificationId));
        } else {
            log.info("Declined notification {}, updating request decline tracking", notificationId);
            return updateRequestAfterDecline(requestId)
                    .doOnSuccess(v -> log.info("Completed async processing for notification response {}", notificationId));
        }
    }

    private Mono<Void> updateRequestAfterDecline(String requestId) {
        return requestRepository.findById(requestId)
                .flatMap(request -> notificationRepository.findByRequestId(requestId)
                        .collectList()
                        .flatMap(notifications -> {
                            long declinedCount = notifications.stream()
                                    .filter(n -> n.getStatus() == NotificationStatus.DECLINED)
                                    .count();
                            long totalNotified = notifications.size();

                            log.info("Request {} — {}/{} drivers declined", requestId, declinedCount, totalNotified);

                            if (declinedCount >= totalNotified && totalNotified > 0) {
                                request.setStatus(RequestStatus.FAILED);
                                return requestRepository.save(request)
                                        .doOnSuccess(r -> {
                                            log.info("All drivers declined request {} — status set to FAILED", requestId);
                                            wsNotificationService.notifyRequestUpdate(
                                                    request.getUserId(), requestId,
                                                    RequestStatus.FAILED.name(),
                                                    "All drivers declined your request #" + requestId + " — no delivery available");
                                            wsNotificationService.broadcastRequestUpdate(
                                                    requestId,
                                                    RequestStatus.FAILED.name(),
                                                    "Request #" + requestId + " failed — no drivers accepted");
                                        });
                            } else {
                                return requestRepository.save(request)
                                        .doOnSuccess(r -> {
                                            wsNotificationService.notifyRequestUpdate(
                                                    request.getUserId(), requestId,
                                                    request.getStatus().name(),
                                                    "A driver declined request #" + requestId + " (" + declinedCount + "/" + totalNotified + " declined)");
                                            wsNotificationService.broadcastRequestUpdate(
                                                    requestId,
                                                    request.getStatus().name(),
                                                    "Driver declined request #" + requestId + " (" + declinedCount + "/" + totalNotified + ")");
                                        });
                            }
                        })
                        .then());
    }

    public Mono<Void> notifyDrivers(Request request, java.util.List<String> driverIds) {
        log.info("Notifying {} drivers for request {}", driverIds.size(), request.getId());
        return Flux.fromIterable(driverIds)
                .flatMap(driverId -> {
                    Notification notification = new Notification();
                    notification.setDriverId(driverId);
                    notification.setRequestId(request.getId());
                    notification.setMessage("New delivery request: " + request.getDescription() + ". Weight: " + request.getWeight() + "kg. Accept?");
                    notification.setType("NEW_REQUEST");
                    notification.setExpiresAt(LocalDateTime.now().plusMinutes(30));
                    return notificationRepository.save(notification)
                            .doOnNext(saved -> {
                                request.getNotifiedDrivers().add(driverId);
                                log.debug("Sent notification to driver {} for request {}", driverId, request.getId());
                            });
                })
                .then()
                .doOnSuccess(v -> log.info("Completed notifying drivers for request {}", request.getId()));
    }
}

