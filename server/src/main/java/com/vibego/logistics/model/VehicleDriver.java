package com.vibego.logistics.model;

import com.vibego.logistics.enums.DriverStatus;
import lombok.*;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "vehicle_drivers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true)
public class VehicleDriver extends BaseEntity {

    private String vehicleId;
    private String driverId;

    @Builder.Default
    private DriverStatus status = DriverStatus.AVAILABLE; // or specific association status
}

