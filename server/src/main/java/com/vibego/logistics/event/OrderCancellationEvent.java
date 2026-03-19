package com.vibego.logistics.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class OrderCancellationEvent extends ApplicationEvent {
    private final String orderId;

    public OrderCancellationEvent(Object source, String orderId) {
        super(source);
        this.orderId = orderId;
    }
}
