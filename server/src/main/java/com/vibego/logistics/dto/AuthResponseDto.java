package com.vibego.logistics.dto;

import com.vibego.logistics.enums.ProfileType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * DTO for authentication response.
 * Contains JWT token and user information including permissions.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponseDto {
    
    private String token;
    private String username;
    private String userId;
    private ProfileType profileType;
    private Set<ProfileType> availableProfileTypes;
    private Set<String> permissions;
    private String vehicleId; // For drivers
}

