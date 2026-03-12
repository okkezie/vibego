package com.vibego.logistics.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Sends real-time WebSocket notifications to connected clients via STOMP.
 *
 * <h3>Destinations (user-specific, resolved via Principal)</h3>
 * <ul>
 *   <li>{@code /user/{username}/queue/requests}       — request lifecycle updates (for the customer)</li>
 *   <li>{@code /user/{username}/queue/orders}          — order lifecycle updates (for the driver)</li>
 *   <li>{@code /user/{username}/queue/notifications}   — new notification alerts (for the driver)</li>
 *   <li>{@code /user/{username}/queue/locations}       — location updates (for user or driver)</li>
 * </ul>
 *
 * <h3>Broadcast destinations</h3>
 * <ul>
 *   <li>{@code /topic/requests/{requestId}}  — anyone watching a specific request</li>
 *   <li>{@code /topic/orders/{orderId}}      — anyone watching a specific order</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WebSocketNotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    // ── User-targeted messages ──────────────────────────────────────────────

    /**
     * Notify a specific user about a request status change.
     */
    public void notifyRequestUpdate(String username, Long requestId, String status, String message) {
        Map<String, Object> payload = buildPayload("REQUEST_UPDATE", message);
        payload.put("requestId", requestId);
        payload.put("status", status);

        messagingTemplate.convertAndSendToUser(username, "/queue/requests", payload);
        log.info("WS → user '{}' /queue/requests — request #{} → {}", username, requestId, status);

        // Also broadcast to anyone watching this specific request
        String requestTopic = "/topic/requests/" + requestId;
        messagingTemplate.convertAndSend(requestTopic, (Object) payload, java.util.Collections.<String, Object>emptyMap());
    }

    /**
     * Notify a specific user about an order status change.
     */
    public void notifyOrderUpdate(String username, Long orderId, String status, String message) {
        Map<String, Object> payload = buildPayload("ORDER_UPDATE", message);
        payload.put("orderId", orderId);
        payload.put("status", status);

        messagingTemplate.convertAndSendToUser(username, "/queue/orders", payload);
        log.info("WS → user '{}' /queue/orders — order #{} → {}", username, orderId, status);

        // Also broadcast to anyone watching this specific order
        String orderTopic = "/topic/orders/" + orderId;
        messagingTemplate.convertAndSend(orderTopic, (Object) payload, java.util.Collections.<String, Object>emptyMap());
    }

    /**
     * Notify a driver user that they have a new pending notification.
     */
    public void notifyNewDriverNotification(String username, Long notificationId, Long requestId, String message) {
        Map<String, Object> payload = buildPayload("NEW_NOTIFICATION", message);
        payload.put("notificationId", notificationId);
        payload.put("requestId", requestId);

        messagingTemplate.convertAndSendToUser(username, "/queue/notifications", payload);
        log.info("WS → user '{}' /queue/notifications — new notification #{} for request #{}", username, notificationId, requestId);
    }

    /**
     * Broadcast a new request notification to all connected drivers.
     */
    public void broadcastDriverRequestNotification(Long requestId, String message) {
        Map<String, Object> payload = buildPayload("REQUEST_BROADCAST", message);
        payload.put("requestId", requestId);

        messagingTemplate.convertAndSend("/topic/driver/requests", (Object) payload);
        log.info("WS → /topic/driver/requests — broadcast request #{}", requestId);
    }

    /**
     * Broadcast a request update to all connected users (including the customer app).
     */
    public void broadcastRequestUpdate(Long requestId, String status, String message) {
        Map<String, Object> payload = buildPayload("REQUEST_UPDATE", message);
        payload.put("requestId", requestId);
        payload.put("status", status);

        messagingTemplate.convertAndSend("/topic/requests", (Object) payload);
        log.info("WS → /topic/requests — request #{} → {}", requestId, status);
    }

    /**
     * Notify a driver user about the outcome of their notification response.
     */
    public void notifyNotificationResponse(String username, Long notificationId, boolean accepted, String message) {
        Map<String, Object> payload = buildPayload("NOTIFICATION_RESPONSE", message);
        payload.put("notificationId", notificationId);
        payload.put("accepted", accepted);

        messagingTemplate.convertAndSendToUser(username, "/queue/notifications", payload);
        log.info("WS → user '{}' /queue/notifications — response for notification #{} (accepted: {})", username, notificationId, accepted);
    }

    /**
     * Notify a user about their latest location update.
     */
    public void notifyUserLocationUpdate(String username, com.vibego.logistics.model.LocationRecord record) {
        Map<String, Object> payload = buildPayload("LOCATION_UPDATE", "Location updated");
        payload.put("userId", record.getUserId());
        payload.put("driverId", record.getDriverId());
        payload.put("vehicleId", record.getVehicleId());
        payload.put("latitude", record.getLatitude());
        payload.put("longitude", record.getLongitude());
        payload.put("recordedAt", record.getCreatedAt());

        messagingTemplate.convertAndSendToUser(username, "/queue/locations", payload);
        log.info("WS → user '{}' /queue/locations — location update", username);
    }

    // ── Helpers ─────────────────────────────────────────────────────────────

    private Map<String, Object> buildPayload(String type, String message) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("type", type);
        payload.put("message", message);
        payload.put("timestamp", LocalDateTime.now().toString());
        return payload;
    }
}