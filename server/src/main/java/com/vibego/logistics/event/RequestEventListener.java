package com.vibego.logistics.event;

import com.vibego.logistics.enums.RequestStatus;
import com.vibego.logistics.service.RequestService;
import com.vibego.logistics.service.WebSocketNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class RequestEventListener {

    private final RequestService requestService;

    private final WebSocketNotificationService wsNotificationService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleRequestEvent(RequestEvent event) {
        log.info("Received request created event for ID: {} (after transaction commit)", event.getRequestId());

        // WS: notify the customer that their request was created
        wsNotificationService.notifyRequestUpdate(
                event.getUserId(), event.getRequestId(),
                RequestStatus.PENDING.name(),
                "Your delivery request #" + event.getRequestId() + " has been created");

        // WS: broadcast to all drivers immediately
        wsNotificationService.broadcastDriverRequestNotification(
                event.getRequestId(),
                "New delivery request #" + event.getRequestId() + " awaiting drivers");

        requestService.processRequest(event.getRequestId());
        log.info("Completed handling request event for ID: {}", event.getRequestId());
    }
}
