package com.vibego.logistics.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class NotificationResponseEvent extends ApplicationEvent {
    private final String notificationId;
    private final boolean accept;
    private final String driverId;
    private final String requestId;

    public NotificationResponseEvent(Object source, String notificationId, boolean accept, String driverId, String requestId) {
        super(source);
        this.notificationId = notificationId;
        this.accept = accept;
        this.driverId = driverId;
        this.requestId = requestId;
    }
}
