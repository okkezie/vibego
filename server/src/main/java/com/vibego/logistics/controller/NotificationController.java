package com.vibego.logistics.controller;

import com.vibego.logistics.dto.ApiResponse;
import com.vibego.logistics.dto.NotificationDto;
import com.vibego.logistics.security.Permission;
import com.vibego.logistics.service.NotificationService;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@Validated
@RequiredArgsConstructor
@Slf4j
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/driver/{driverId}")
    @PreAuthorize("hasAuthority('" + Permission.NOTIFICATION_READ + "')")
    public ResponseEntity<ApiResponse<List<NotificationDto>>> getNotifications(@PathVariable @Positive Long driverId) {
        log.info("Received request for notifications of driver: {}", driverId);
        List<NotificationDto> notifications = notificationService.getDriverNotifications(driverId);
        log.info("Returning {} notifications for driver: {}", notifications.size(), driverId);
        return ResponseEntity.ok(ApiResponse.success("Driver notifications", notifications));
    }

    @PostMapping("/{id}/respond")
    @PreAuthorize("hasAuthority('" + Permission.NOTIFICATION_WRITE + "')")
    public ResponseEntity<ApiResponse<NotificationDto>> respondToNotification(
            @PathVariable @Positive Long id,
            @RequestParam boolean accept,
            @RequestParam @Positive Long driverId) {
        log.info("Received response to notification ID: {} from driver {} (accept: {})", id, driverId, accept);
        NotificationDto updated = notificationService.respondToNotification(id, accept, driverId);
        log.info("Processed response for notification ID: {} (new status: {})", id, updated.getStatus());
        return ResponseEntity.ok(ApiResponse.success("Notification response recorded", updated));
    }
}

