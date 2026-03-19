package com.vibego.logistics.event;

import com.vibego.logistics.enums.RequestStatus;
import com.vibego.logistics.service.WebSocketNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class RequestEventListener {

    private final WebSocketNotificationService wsNotificationService;

    @EventListener
    public void handleRequestEvent(RequestEvent event) {
        log.info("Received request created event for ID: {}", event.getRequestId());

        // WS: notify the customer that their request was created
        wsNotificationService.notifyRequestUpdate(
                event.getUserId(), event.getRequestId(),
                RequestStatus.PENDING.name(),
                "Your delivery request #" + event.getRequestId() + " has been created");

        // WS: broadcast to all drivers immediately
        wsNotificationService.broadcastDriverRequestNotification(
                event.getRequestId(),
                "New delivery request #" + event.getRequestId() + " awaiting drivers");

        log.info("Completed handling request event for ID: {}", event.getRequestId());
    }
}
