package com.vibego.logistics.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class RequestEvent extends ApplicationEvent {
    private final String requestId;
    private final String userId;

    public RequestEvent(Object source, String requestId, String userId) {
        super(source);
        this.requestId = requestId;
        this.userId = userId;
    }
}
