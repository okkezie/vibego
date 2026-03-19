package com.vibego.logistics.model;

import com.vibego.logistics.enums.RequestStatus;
import lombok.*;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.HashSet;
import java.util.Set;

@Document(collection = "requests")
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

    private String orderId;

    @Builder.Default
    private RequestStatus status = RequestStatus.PENDING;

    @Builder.Default
    private Integer driversNotified = 0;
    @Builder.Default
    private Integer driversAccepted = 0;
    @Builder.Default
    private Integer driversFound = 0;

    private String callbackUrl;

    @Builder.Default
    private Set<String> notifiedDrivers = new HashSet<>();
}

