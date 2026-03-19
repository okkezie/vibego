package com.vibego.logistics.model;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.vibego.logistics.enums.ProfileType;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Abstract base class for all user profiles.
 * Each profile type (Customer, Driver, Admin) extends this class.
 * Embedded in User document.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
    @JsonSubTypes.Type(value = CustomerProfile.class, name = "CUSTOMER"),
    @JsonSubTypes.Type(value = DriverProfile.class, name = "DRIVER"),
    @JsonSubTypes.Type(value = AdminProfile.class, name = "ADMIN")
})
@Data
@EqualsAndHashCode(callSuper = true)
public abstract class UserProfile extends BaseEntity {

    private String userId;

    private ProfileType profileType;

    /**
     * Returns the profile type for this profile.
     * Implemented by each subclass.
     *
     * @return The ProfileType enum value
     */
    public abstract ProfileType getType();
}
