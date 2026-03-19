package com.vibego.logistics.service;

import com.vibego.logistics.dto.RequestDto;
import com.vibego.logistics.enums.RequestStatus;
import com.vibego.logistics.event.RequestEvent;
import com.vibego.logistics.model.Request;
import com.vibego.logistics.repository.OrderRepository;
import com.vibego.logistics.repository.RequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Slf4j
public class RequestService {

    private final RequestRepository requestRepository;
    private final OrderRepository orderRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final WebSocketNotificationService wsNotificationService;

    public Mono<RequestDto> createRequest(RequestDto requestDto) {
        log.info("Creating request for user: {}", requestDto.getUserId());
        Request request = mapToEntity(requestDto);
        request.setStatus(RequestStatus.PENDING);
        return requestRepository.save(request)
                .doOnNext(saved -> {
                    eventPublisher.publishEvent(new RequestEvent(this, saved.getId(), saved.getUserId()));
                    log.info("Request created with ID: {} and status: {}", saved.getId(), saved.getStatus());
                })
                .map(this::mapToDto);
    }

    public Mono<RequestDto> getRequestStatus(String id) {
        return requestRepository.findById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("Request not found")))
                .map(this::mapToDto);
    }

    public Flux<RequestDto> getAllRequests() {
        return requestRepository.findAll()
                .map(this::mapToDto);
    }

    public Mono<RequestDto> updateRequestStatus(String id, RequestStatus status) {
        return requestRepository.findById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("Request not found")))
                .flatMap(request -> {
                    request.setStatus(status);
                    return requestRepository.save(request);
                })
                .flatMap(saved -> {
                    // WS: notify customer of status change
                    wsNotificationService.notifyRequestUpdate(
                            saved.getUserId(), saved.getId(),
                            status.name(),
                            "Request #" + saved.getId() + " status updated to " + status.name());
                    return Mono.just(mapToDto(saved));
                });
    }

    // Map methods
    private Request mapToEntity(RequestDto dto) {
        Request entity = new Request();
        entity.setUserId(dto.getUserId());
        entity.setPackageType(dto.getPackageType());
        entity.setWeight(dto.getWeight());
        entity.setFragility(dto.getFragility());
        entity.setDescription(dto.getDescription());
        entity.setUrgency(dto.getUrgency());
        entity.setCategory(dto.getCategory());
        entity.setPickupLocation(dto.getPickupLocation());
        entity.setPickupLatitude(dto.getPickupLatitude());
        entity.setPickupLongitude(dto.getPickupLongitude());
        entity.setDeliveryLocation(dto.getDeliveryLocation());
        entity.setDeliveryLatitude(dto.getDeliveryLatitude());
        entity.setDeliveryLongitude(dto.getDeliveryLongitude());
        entity.setCallbackUrl(dto.getCallbackUrl());
        return entity;
    }

    private RequestDto mapToDto(Request entity) {
        RequestDto dto = new RequestDto();
        dto.setId(entity.getId());
        dto.setUserId(entity.getUserId());
        dto.setPackageType(entity.getPackageType());
        dto.setWeight(entity.getWeight());
        dto.setFragility(entity.getFragility());
        dto.setDescription(entity.getDescription());
        dto.setUrgency(entity.getUrgency());
        dto.setCategory(entity.getCategory());
        dto.setPickupLocation(entity.getPickupLocation());
        dto.setPickupLatitude(entity.getPickupLatitude());
        dto.setPickupLongitude(entity.getPickupLongitude());
        dto.setDeliveryLocation(entity.getDeliveryLocation());
        dto.setDeliveryLatitude(entity.getDeliveryLatitude());
        dto.setDeliveryLongitude(entity.getDeliveryLongitude());
        dto.setOrderId(entity.getOrderId());
        dto.setStatus(entity.getStatus());
        dto.setDriversNotified(entity.getDriversNotified());
        dto.setDriversAccepted(entity.getDriversAccepted());
        dto.setDriversFound(entity.getDriversFound());
        dto.setCallbackUrl(entity.getCallbackUrl());
        dto.setNotifiedDrivers(entity.getNotifiedDrivers());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());

        // Fetch order status if order exists
        if (entity.getOrderId() != null) {
            orderRepository.findById(entity.getOrderId())
                    .map(order -> order.getStatus().name())
                    .doOnSuccess(dto::setOrderStatus)
                    .subscribe();
        }

        return dto;
    }
}

