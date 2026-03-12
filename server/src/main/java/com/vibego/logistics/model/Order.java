package com.vibego.logistics.model;

import jakarta.persistence.*;
import com.vibego.logistics.enums.OrderStatus;
import lombok.*;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true)
public class Order extends BaseEntity {

    private Long requestId;
    private Long vehicleId;
    private Long driverId;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private OrderStatus status = OrderStatus.PENDING;
}

