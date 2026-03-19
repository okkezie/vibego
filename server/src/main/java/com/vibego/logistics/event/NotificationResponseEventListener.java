package com.vibego.logistics.event;

import com.vibego.logistics.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import reactor.core.scheduler.Schedulers;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationResponseEventListener {

    private final NotificationService notificationService;

    @EventListener
    public void handleResponseEvent(NotificationResponseEvent event) {
        log.info("Received notification response event for ID: {} (accept: {})", event.getNotificationId(), event.isAccept());
        notificationService.processNotificationResponse(event.getNotificationId(), event.isAccept(), event.getDriverId(), event.getRequestId())
                .subscribeOn(Schedulers.boundedElastic())
                .subscribe(
                        v -> log.info("Completed handling response event for notification ID: {}", event.getNotificationId()),
                        e -> log.error("Error handling response event for notification ID: {}", event.getNotificationId(), e)
                );
    }
}
