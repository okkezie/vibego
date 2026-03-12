package com.vibego.logistics.dto;

import com.vibego.logistics.enums.ProfileType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for adding a new profile to an existing user.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddProfileRequestDto {
    
    @NotNull
    private ProfileType profileType;

    // Customer-specific fields
    private String address;
    private String addressCity;
    private String addressState;
    private String addressZipCode;
    private String defaultPickupLocation;
    private String defaultDeliveryLocation;

    // Driver-specific fields
    private String name;
    private String gender;
    private String dob;
    private String identityType;
    private String identityNumber;
    private String educationLevel;
    private String phone;
    private String licenseNumber;
    private String licenseExpiry;

    // Admin-specific fields
    private Integer adminLevel;
    private String department;
}
