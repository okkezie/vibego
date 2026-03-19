package com.vibego.logistics.model;

import com.vibego.logistics.enums.ProfileType;
import lombok.*;

/**
 * Customer profile.
 * Contains customer-specific information and extends UserProfile.
 * Embedded in User document.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerProfile extends UserProfile {

    private String address;
    private String addressCity;
    private String addressState;
    private String addressZipCode;

    private String defaultPickupLocation;

    private String defaultDeliveryLocation;

    private String preferences; // JSON or serialized preferences

    @Override
    public ProfileType getType() {
        return ProfileType.CUSTOMER;
    }
}
