package com.vibego.logistics.handler;

import com.vibego.logistics.dto.ApiResponse;
import com.vibego.logistics.dto.RequestDto;
import com.vibego.logistics.enums.RequestStatus;
import com.vibego.logistics.service.RequestService;
import jakarta.validation.Validator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import static org.springframework.web.reactive.function.server.ServerResponse.badRequest;
import static org.springframework.web.reactive.function.server.ServerResponse.ok;

/**
 * Handler for request-related functional endpoints.
 */
@Component
@Slf4j
public class RequestHandler extends BaseHandler {

    private final RequestService requestService;

    public RequestHandler(Validator validator, RequestService requestService) {
        super(validator);
        this.requestService = requestService;
    }

    public Mono<ServerResponse> createRequest(ServerRequest request) {
        log.info("[CREATE_REQUEST] Processing new request from {}", request.remoteAddress());
        return request.bodyToMono(RequestDto.class)
                .doOnNext(dto -> log.debug("[CREATE_REQUEST] Creating request for user: {}", dto.getUserId()))
                .flatMap(this::validate)
                .flatMap(requestService::createRequest)
                .flatMap(req -> {
                    log.info("[CREATE_REQUEST] Successfully created request ID: {} for user: {}", req.getId(), req.getUserId());
                    return ok().bodyValue(ApiResponse.success("Request created", req));
                })
                .onErrorResume(e -> {
                    log.warn("[CREATE_REQUEST] Failed to create request: {}", e.getMessage());
                    return badRequest().bodyValue(ApiResponse.failure(e.getMessage(), null));
                });
    }

    public Mono<ServerResponse> getRequestStatus(ServerRequest request) {
        String id = request.pathVariable("id");
        log.info("[GET_REQUEST] Fetching request status for ID: {}", id);
        return requestService.getRequestStatus(id)
                .flatMap(req -> {
                    log.debug("[GET_REQUEST] Retrieved request ID: {} with status: {}", id, req.getStatus());
                    return ok().bodyValue(ApiResponse.success("Request status retrieved", req));
                })
                .onErrorResume(e -> {
                    log.warn("[GET_REQUEST] Request not found: {}", id);
                    return ServerResponse.notFound().build();
                });
    }

    public Mono<ServerResponse> updateStatus(ServerRequest request) {
        String id = request.pathVariable("id");
        log.info("[UPDATE_REQUEST] Updating status for request ID: {}", id);
        return validateRequiredParam(request, "status")
                .flatMap(statusStr -> {
                    try {
                        RequestStatus status = RequestStatus.valueOf(statusStr);
                        log.debug("[UPDATE_REQUEST] Setting status to: {} for request ID: {}", status, id);
                        return requestService.updateRequestStatus(id, status)
                                .flatMap(req -> {
                                    log.info("[UPDATE_REQUEST] Updated request ID: {} to status: {}", id, status);
                                    return ok().bodyValue(ApiResponse.success("Request status updated", req));
                                });
                    } catch (IllegalArgumentException e) {
                        log.warn("[UPDATE_REQUEST] Invalid status value: {}", statusStr);
                        return Mono.error(new IllegalArgumentException("Invalid status: " + statusStr + 
                                ". Valid values: " + java.util.Arrays.toString(RequestStatus.values())));
                    }
                })
                .onErrorResume(e -> {
                    log.warn("[UPDATE_REQUEST] Failed to update request ID: {} - {}", id, e.getMessage());
                    return badRequest().bodyValue(ApiResponse.failure(e.getMessage(), null));
                });
    }

    public Mono<ServerResponse> getAllRequests(ServerRequest request) {
        log.info("[GET_ALL_REQUESTS] Fetching all requests");
        return requestService.getAllRequests()
                .collectList()
                .flatMap(requests -> {
                    log.info("[GET_ALL_REQUESTS] Retrieved {} requests", requests.size());
                    return ok().bodyValue(ApiResponse.success("Requests retrieved", requests));
                });
    }
}