package com.vibego.logistics.event;

import com.vibego.logistics.model.Request;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.util.List;

@Getter
public class NotificationEvent extends ApplicationEvent {
    private final Request request;
    private final List<String> driverIds;

    public NotificationEvent(Object source, Request request, List<String> driverIds) {
        super(source);
        this.request = request;
        this.driverIds = driverIds;
    }
}

