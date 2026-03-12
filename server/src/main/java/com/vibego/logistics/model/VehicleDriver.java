package com.vibego.logistics.model;

import jakarta.persistence.*;
import com.vibego.logistics.enums.DriverStatus;
import lombok.*;

@Entity
@Table(name = "vehicle_drivers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true)
public class VehicleDriver extends BaseEntity {

    private Long vehicleId;
    private Long driverId;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private DriverStatus status = DriverStatus.AVAILABLE; // or specific association status
}

