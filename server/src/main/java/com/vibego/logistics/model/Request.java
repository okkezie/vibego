package com.vibego.logistics.model;

import jakarta.persistence.*;
import com.vibego.logistics.enums.RequestStatus;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "requests")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true, exclude = "notifiedDrivers")
public class Request extends BaseEntity {

    private String userId;

    private String packageType; // e.g., "electronics", "documents"
    private Double weight;
    private Boolean fragility;
    private String description;
    private String urgency; // "low", "medium", "high"
    private String category;
    private String pickupLocation;
    private Double pickupLatitude;
    private Double pickupLongitude;
    private String deliveryLocation;
    private Double deliveryLatitude;
    private Double deliveryLongitude;

    @Column(name = "order_id")
    private Long orderId;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private RequestStatus status = RequestStatus.PENDING;

    @Builder.Default
    private Integer driversNotified = 0;
    @Builder.Default
    private Integer driversAccepted = 0;
    @Builder.Default
    private Integer driversFound = 0;

    private String callbackUrl;

    @ElementCollection
    @CollectionTable(name = "request_notified_drivers", joinColumns = @JoinColumn(name = "request_id"))
    @Column(name = "driver_id")
    @Builder.Default
    private Set<Long> notifiedDrivers = new HashSet<>();
}

