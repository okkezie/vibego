package com.vibego.logistics.model;

import jakarta.persistence.*;
import com.vibego.logistics.enums.NotificationStatus;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true)
public class Notification extends BaseEntity {

    private Long driverId;
    private Long requestId;
    private String message;
    @Column(name = "notification_type")
    private String type; // e.g., "NEW_REQUEST"

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private NotificationStatus status = NotificationStatus.PENDING;

    private LocalDateTime expiresAt;
}

