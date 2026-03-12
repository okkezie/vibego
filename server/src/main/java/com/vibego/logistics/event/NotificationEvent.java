package com.vibego.logistics.event;

import com.vibego.logistics.model.DriverProfile;
import com.vibego.logistics.model.Request;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.util.List;

@Getter
public class NotificationEvent extends ApplicationEvent {
    private final Request request;
    private final List<DriverProfile> drivers;

    public NotificationEvent(Object source, Request request, List<DriverProfile> drivers) {
        super(source);
        this.request = request;
        this.drivers = drivers;
    }
}

