package com.vibego.logistics.model;

import com.vibego.logistics.enums.ProfileType;
import lombok.*;

/**
 * Admin profile.
 * Contains admin-specific information and extends UserProfile.
 * Embedded in User document.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminProfile extends UserProfile {

    @Builder.Default
    private Integer adminLevel = 1;

    private String department;

    @Builder.Default
    private Boolean canManageUsers = true;

    @Builder.Default
    private Boolean canManageDrivers = true;

    @Builder.Default
    private Boolean canManageVehicles = true;

    @Builder.Default
    private Boolean canViewReports = true;

    @Builder.Default
    private Boolean canManageSettings = false;

    @Override
    public ProfileType getType() {
        return ProfileType.ADMIN;
    }
}
