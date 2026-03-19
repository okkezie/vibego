package com.vibego.logistics.dto;

import com.vibego.logistics.enums.ProfileType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for login request.
 * Includes profileType to specify which profile to authenticate as.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequestDto {
    
    @NotBlank
    private String username;

    @NotBlank
    private String password;

    @NotNull
    private ProfileType profileType;

    private String vehicleId; // For drivers to select their active vehicle
}

