package com.vibego.logistics.model;

import lombok.*;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "location_records")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class LocationRecord extends BaseEntity {

    private String userId;

    private String driverId;

    private String vehicleId;

    private Double latitude;

    private Double longitude;

    @Builder.Default
    private Boolean active = true;
}

