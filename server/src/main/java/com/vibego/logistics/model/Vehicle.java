package com.vibego.logistics.model;

import com.vibego.logistics.enums.VehicleStatus;
import lombok.*;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "vehicles")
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
    private Integer year;
    private String condition;
    private String type; // e.g., "BIKE", "VAN", "TRUCK"

    @Builder.Default
    private VehicleStatus status = VehicleStatus.AVAILABLE;

    private Double currentLatitude;
    private Double currentLongitude;
    private LocalDateTime locationUpdatedAt;
}

