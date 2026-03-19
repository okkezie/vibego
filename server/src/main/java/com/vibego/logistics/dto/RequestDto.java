package com.vibego.logistics.dto;

import com.vibego.logistics.enums.RequestStatus;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RequestDto {
    private String id;

    @NotBlank
    private String userId;

    @NotBlank
    private String packageType;

    @Positive
    private Double weight;

    private Boolean fragility;

    @Size(max = 500)
    private String description;

    @NotBlank
    private String urgency;

    @NotBlank
    private String category;

    @NotBlank
    private String pickupLocation;

    @DecimalMin("-90.0")
    @DecimalMax("90.0")
    private Double pickupLatitude;

    @DecimalMin("-180.0")
    @DecimalMax("180.0")
    private Double pickupLongitude;

    @NotBlank
    private String deliveryLocation;

    @DecimalMin("-90.0")
    @DecimalMax("90.0")
    private Double deliveryLatitude;

    @DecimalMin("-180.0")
    @DecimalMax("180.0")
    private Double deliveryLongitude;

    private String orderId;
    private String orderStatus;
    private RequestStatus status;
    private Integer driversNotified;
    private Integer driversAccepted;
    private Integer driversFound;

    private String callbackUrl;

    private Set<String> notifiedDrivers;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
