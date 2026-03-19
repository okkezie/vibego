package com.vibego.logistics.model;

import com.vibego.logistics.enums.DriverStatus;
import com.vibego.logistics.enums.ProfileType;
import lombok.*;
import org.springframework.data.mongodb.core.index.Indexed;

import java.time.LocalDate;

/**
 * Driver profile.
 * Contains driver-specific information and extends UserProfile.
 * Embedded in User document.
 */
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

    @Builder.Default
    private DriverStatus status = DriverStatus.AVAILABLE;

    private String activeVehicleId;

    private String licenseNumber;

    private LocalDate licenseExpiry;

    @Builder.Default
    private Boolean licenseVerified = false;

    @Override
    public ProfileType getType() {
        return ProfileType.DRIVER;
    }
}
