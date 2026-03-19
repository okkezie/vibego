package com.vibego.logistics.event;

import com.vibego.logistics.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import reactor.core.scheduler.Schedulers;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderCancellationEventListener {

    private final OrderService orderService;

    @EventListener
    public void handleCancellationEvent(OrderCancellationEvent event) {
        log.info("Received order cancellation event for ID: {}", event.getOrderId());
        orderService.processOrderCancellation(event.getOrderId())
                .subscribeOn(Schedulers.boundedElastic())
                .subscribe(
                        v -> log.info("Completed handling cancellation event for order ID: {}", event.getOrderId()),
                        e -> log.error("Error handling cancellation event for order ID: {}", event.getOrderId(), e)
                );
    }
}
