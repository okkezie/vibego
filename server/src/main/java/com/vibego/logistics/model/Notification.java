package com.vibego.logistics.model;

import com.vibego.logistics.enums.NotificationStatus;
import lombok.*;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true)
public class Notification extends BaseEntity {

    private String driverId;
    private String requestId;
    private String message;
    private String type; // e.g., "NEW_REQUEST"

    @Builder.Default
    private NotificationStatus status = NotificationStatus.PENDING;

    private LocalDateTime expiresAt;
}

