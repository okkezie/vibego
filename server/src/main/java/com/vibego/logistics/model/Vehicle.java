package com.vibego.logistics.model;

import jakarta.persistence.*;
import com.vibego.logistics.enums.VehicleStatus;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "vehicles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true)
public class Vehicle extends BaseEntity {

    private String name;
    private Double capacity; // in kg or appropriate unit
    private String make;
    private String model;
    @Column(name = "vehicle_year")
    private Integer year;
    @Column(name = "vehicle_condition")
    private String condition;
    @Column(name = "vehicle_type")
    private String type; // e.g., "BIKE", "VAN", "TRUCK"

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private VehicleStatus status = VehicleStatus.AVAILABLE;

    private Double currentLatitude;
    private Double currentLongitude;
    private LocalDateTime locationUpdatedAt;
}

