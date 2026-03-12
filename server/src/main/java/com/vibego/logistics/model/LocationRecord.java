package com.vibego.logistics.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "location_records")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class LocationRecord extends BaseEntity {

    private Long userId;

    private Long driverId;

    private Long vehicleId;

    private Double latitude;

    private Double longitude;

    @Builder.Default
    private Boolean active = true;
}

