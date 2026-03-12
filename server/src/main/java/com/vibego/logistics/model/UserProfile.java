package com.vibego.logistics.model;

import com.vibego.logistics.enums.ProfileType;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Abstract base class for all user profiles.
 * Each profile type (Customer, Driver, Admin) extends this class.
 * Uses JOINED inheritance strategy for efficient querying and clean separation.
 */
@Entity
@Table(name = "user_profiles")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "profile_type", discriminatorType = DiscriminatorType.STRING)
@Data
@EqualsAndHashCode(callSuper = true)
public abstract class UserProfile extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "profile_type", insertable = false, updatable = false)
    private ProfileType profileType;

    /**
     * Returns the profile type for this profile.
     * Implemented by each subclass.
     *
     * @return The ProfileType enum value
     */
    public abstract ProfileType getType();
}
