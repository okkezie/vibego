package com.vibego.logistics.model;

import com.vibego.logistics.enums.DriverStatus;
import com.vibego.logistics.enums.ProfileType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

/**
 * Driver profile entity.
 * Contains driver-specific information and extends UserProfile.
 */
@Entity
@Table(name = "driver_profiles")
@DiscriminatorValue("DRIVER")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DriverProfile extends UserProfile {

    private String name;
    private String gender;
    private LocalDate dob;
    private String address;
    private String addressCity;
    private String addressState;

    @Column(name = "identity_type")
    private String identityType;

    @Column(name = "identity_number", unique = true, nullable = false)
    private String identityNumber;

    @Column(name = "identity_verified")
    @Builder.Default
    private Boolean identityVerified = false;

    @Column(name = "address_verified")
    @Builder.Default
    private Boolean addressVerified = false;

    @Column(name = "education_level")
    private String educationLevel;

    @Column(name = "education_verified")
    @Builder.Default
    private Boolean educationVerified = false;

    private String phone;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private DriverStatus status = DriverStatus.AVAILABLE;

    @Column(name = "active_vehicle_id")
    private Long activeVehicleId;

    @Column(name = "license_number")
    private String licenseNumber;

    @Column(name = "license_expiry")
    private LocalDate licenseExpiry;

    @Column(name = "license_verified")
    @Builder.Default
    private Boolean licenseVerified = false;

    @Override
    public ProfileType getType() {
        return ProfileType.DRIVER;
    }
}
