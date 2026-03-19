package com.vibego.logistics.dto;

import com.vibego.logistics.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDto {
    private String id;

    @NotNull
    private String requestId;

    @NotNull
    private String vehicleId;

    @NotNull
    private String driverId;

    private OrderStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
