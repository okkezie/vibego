package com.vibego.logistics.dto;

import com.vibego.logistics.enums.ProfileType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for user registration request.
 * Contains account type to determine which profile to create.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequestDto {
    
    // Common user fields
    @NotBlank
    @Size(min = 3, max = 50)
    private String username;

    @NotBlank
    @Size(min = 6, max = 100)
    private String password;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

    private String phone;

    private String address;

    // Account type determines which profile to create
    @NotNull
    private ProfileType accountType;

    // Customer-specific fields
    private String addressCity;
    private String addressState;
    private String addressZipCode;
    private String defaultPickupLocation;
    private String defaultDeliveryLocation;

    // Driver-specific fields
    private String name; // Driver display name
    private String gender;
    private String dob; // LocalDate as string (yyyy-MM-dd)
    private String identityType;
    private String identityNumber;
    private String educationLevel;
    private String licenseNumber;
    private String licenseExpiry; // LocalDate as string

    // Admin-specific fields
    private Integer adminLevel;
    private String department;
}

