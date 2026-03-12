package com.vibego.logistics.model;

import com.vibego.logistics.enums.ProfileType;
import jakarta.persistence.*;
import lombok.*;

/**
 * Admin profile entity.
 * Contains admin-specific information and extends UserProfile.
 */
@Entity
@Table(name = "admin_profiles")
@DiscriminatorValue("ADMIN")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminProfile extends UserProfile {

    @Column(name = "admin_level")
    @Builder.Default
    private Integer adminLevel = 1;

    @Column(name = "department")
    private String department;

    @Column(name = "can_manage_users")
    @Builder.Default
    private Boolean canManageUsers = true;

    @Column(name = "can_manage_drivers")
    @Builder.Default
    private Boolean canManageDrivers = true;

    @Column(name = "can_manage_vehicles")
    @Builder.Default
    private Boolean canManageVehicles = true;

    @Column(name = "can_view_reports")
    @Builder.Default
    private Boolean canViewReports = true;

    @Column(name = "can_manage_settings")
    @Builder.Default
    private Boolean canManageSettings = false;

    @Override
    public ProfileType getType() {
        return ProfileType.ADMIN;
    }
}
