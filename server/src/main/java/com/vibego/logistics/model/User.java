package com.vibego.logistics.model;

import com.vibego.logistics.enums.ProfileType;
import com.vibego.logistics.enums.UserStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * User entity representing a single user of the system.
 * A user can have multiple profiles (Customer, Driver, Admin) attached to it.
 */
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true, exclude = "profiles")
public class User extends BaseEntity {

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password; // hashed

    @Column(unique = true, nullable = false)
    private String email;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    private String phone;

    private String address;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private UserStatus status = UserStatus.ACTIVE;

    // Location tracking fields
    @Column(name = "current_latitude")
    private Double currentLatitude;

    @Column(name = "current_longitude")
    private Double currentLongitude;

    @Column(name = "location_updated_at")
    private LocalDateTime locationUpdatedAt;

    // One-to-many relationship with profiles
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<UserProfile> profiles = new ArrayList<>();

    /**
     * Adds a profile to this user.
     *
     * @param profile The profile to add
     */
    public void addProfile(UserProfile profile) {
        profiles.add(profile);
        profile.setUser(this);
    }

    /**
     * Removes a profile from this user.
     *
     * @param profile The profile to remove
     */
    public void removeProfile(UserProfile profile) {
        profiles.remove(profile);
        profile.setUser(null);
    }

    /**
     * Gets all profile types for this user.
     *
     * @return Set of ProfileType enums
     */
    public Set<ProfileType> getProfileTypes() {
        Set<ProfileType> types = new HashSet<>();
        for (UserProfile profile : profiles) {
            types.add(profile.getType());
        }
        return types;
    }

    /**
     * Checks if the user has a specific profile type.
     *
     * @param profileType The profile type to check
     * @return true if user has the profile type
     */
    public boolean hasProfileType(ProfileType profileType) {
        return profiles.stream()
                .anyMatch(p -> p.getType() == profileType);
    }

    /**
     * Gets a profile of a specific type.
     *
     * @param profileType The profile type to get
     * @param <T>         The profile class type
     * @return The profile if found, null otherwise
     */
    @SuppressWarnings("unchecked")
    public <T extends UserProfile> T getProfile(ProfileType profileType) {
        return (T) profiles.stream()
                .filter(p -> p.getType() == profileType)
                .findFirst()
                .orElse(null);
    }

    /**
     * Checks if the user is active.
     *
     * @return true if user status is ACTIVE
     */
    public boolean isActive() {
        return status == UserStatus.ACTIVE;
    }
}

