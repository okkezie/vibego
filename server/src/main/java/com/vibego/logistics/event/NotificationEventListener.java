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
public class NotificationEventListener {

    private final NotificationService notificationService;

    @EventListener
    public void handleNotificationEvent(NotificationEvent event) {
        log.info("Received notification event for request ID: {}", event.getRequest().getId());
        notificationService.notifyDrivers(event.getRequest(), event.getDriverIds())
                .subscribeOn(Schedulers.boundedElastic())
                .subscribe(
                        v -> log.info("Completed handling notification event for request ID: {}", event.getRequest().getId()),
                        e -> log.error("Error handling notification event for request ID: {}", event.getRequest().getId(), e)
                );
    }
}
