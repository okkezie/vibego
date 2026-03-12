package com.vibego.logistics.controller;

import com.vibego.logistics.dto.ApiResponse;
import com.vibego.logistics.dto.RequestDto;
import com.vibego.logistics.enums.RequestStatus;
import com.vibego.logistics.security.Permission;
import com.vibego.logistics.service.RequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/requests")
@RequiredArgsConstructor
@Slf4j
public class RequestController {

    private final RequestService requestService;

    @PostMapping
    @PreAuthorize("hasAuthority('" + Permission.REQUEST_WRITE + "')")
    public ResponseEntity<ApiResponse<RequestDto>> createRequest(@Valid @RequestBody RequestDto requestDto) {
        log.info("Received request to create new delivery request for user: {}", requestDto.getUserId());
        RequestDto created = requestService.createRequest(requestDto);
        log.info("Successfully created request ID: {} with status: {}", created.getId(), created.getStatus());
        return ResponseEntity.accepted().body(ApiResponse.success("Request created", created));
    }

    @GetMapping("/{id}/status")
    @PreAuthorize("hasAuthority('" + Permission.REQUEST_READ + "')")
    public ResponseEntity<ApiResponse<RequestDto>> getRequestStatus(@PathVariable Long id) {
        log.info("Received request for status of request ID: {}", id);
        RequestDto dto = requestService.getRequestStatus(id);
        log.info("Returning status for request ID: {} (status: {})", id, dto.getStatus());
        return ResponseEntity.ok(ApiResponse.success("Request status retrieved", dto));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('" + Permission.REQUEST_WRITE + "') or hasAuthority('" + Permission.REQUEST_CANCEL + "')")
    public ResponseEntity<ApiResponse<RequestDto>> updateStatus(@PathVariable Long id, @RequestParam RequestStatus status) {
        log.info("Received status update for request ID: {} to {}", id, status);
        RequestDto updated = requestService.updateRequestStatus(id, status);
        log.info("Updated and returning status for request ID: {}", id);
        return ResponseEntity.ok(ApiResponse.success("Request status updated", updated));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('" + Permission.REQUEST_READ + "') or hasAuthority('" + Permission.ADMIN_ACCESS + "')")
    public ResponseEntity<ApiResponse<List<RequestDto>>> getAllRequests() {
        log.info("Received request for all requests");
        List<RequestDto> requests = requestService.getAllRequests();
        return ResponseEntity.ok(ApiResponse.success("Requests retrieved", requests));
    }
}

