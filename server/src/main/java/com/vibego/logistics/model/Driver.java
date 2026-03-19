package com.vibego.logistics.model;

import com.vibego.logistics.enums.DriverStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Document(collection = "drivers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Driver {

    @Id
    private String id;

    private String name;
    private String gender;
    private LocalDate dob;
    private String address;
    private String addressCity;
    private String addressState;
    private String identityType;

    @Indexed(unique = true, sparse = true)
    private String identityNumber;

    @Builder.Default
    private Boolean identityVerified = false;
    @Builder.Default
    private Boolean addressVerified = false;
    private String educationLevel;
    @Builder.Default
    private Boolean educationVerified = false;
    private String phone;

    @Indexed(unique = true, sparse = true)
    private String email;

    private String userId; // link to User table

    @Builder.Default
    private DriverStatus status = DriverStatus.AVAILABLE;

    private String activeVehicleId;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();
}
