package com.vibego.logistics.handler;

import com.vibego.logistics.dto.ApiResponse;
import com.vibego.logistics.service.NotificationService;
import jakarta.validation.Validator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import static org.springframework.web.reactive.function.server.ServerResponse.badRequest;
import static org.springframework.web.reactive.function.server.ServerResponse.ok;

/**
 * Handler for notification-related functional endpoints.
 */
@Component
@Slf4j
public class NotificationHandler extends BaseHandler {

    private final NotificationService notificationService;

    public NotificationHandler(Validator validator, NotificationService notificationService) {
        super(validator);
        this.notificationService = notificationService;
    }

    public Mono<ServerResponse> getNotifications(ServerRequest request) {
        String driverId = request.pathVariable("driverId");
        log.info("[GET_NOTIFICATIONS] Fetching notifications for driver: {}", driverId);
        return notificationService.getDriverNotifications(driverId)
                .collectList()
                .flatMap(notifications -> {
                    log.info("[GET_NOTIFICATIONS] Retrieved {} notifications for driver: {}", notifications.size(), driverId);
                    return ok().bodyValue(ApiResponse.success("Driver notifications", notifications));
                });
    }

    public Mono<ServerResponse> respondToNotification(ServerRequest request) {
        String id = request.pathVariable("id");
        log.info("[RESPOND_NOTIFICATION] Processing response for notification ID: {}", id);

        return validateRequiredParam(request, "accept")
                .flatMap(acceptStr -> {
                    boolean accept = Boolean.parseBoolean(acceptStr);
                    log.debug("[RESPOND_NOTIFICATION] Response value: {} for notification ID: {}", accept, id);
                    return validateRequiredParam(request, "driverId")
                            .flatMap(driverId -> {
                                log.debug("[RESPOND_NOTIFICATION] Driver ID: {} responding to notification: {}", driverId, id);
                                return notificationService.respondToNotification(id, accept, driverId)
                                        .flatMap(notification -> {
                                            log.info("[RESPOND_NOTIFICATION] Driver {} {} notification {}", 
                                                    driverId, accept ? "accepted" : "declined", id);
                                            return ok().bodyValue(ApiResponse.success("Notification response recorded", notification));
                                        });
                            });
                })
                .onErrorResume(e -> {
                    log.warn("[RESPOND_NOTIFICATION] Failed to respond to notification ID: {} - {}", id, e.getMessage());
                    return badRequest().bodyValue(ApiResponse.failure(e.getMessage(), null));
                });
    }
}