package com.vibego.logistics.model;

import com.vibego.logistics.enums.OrderStatus;
import lombok.*;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true)
public class Order extends BaseEntity {

    private String requestId;
    private String vehicleId;
    private String driverId;

    @Builder.Default
    private OrderStatus status = OrderStatus.PENDING;
}

