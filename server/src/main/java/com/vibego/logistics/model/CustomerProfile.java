package com.vibego.logistics.model;

import com.vibego.logistics.enums.ProfileType;
import jakarta.persistence.*;
import lombok.*;

/**
 * Customer profile entity.
 * Contains customer-specific information and extends UserProfile.
 */
@Entity
@Table(name = "customer_profiles")
@DiscriminatorValue("CUSTOMER")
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

    @Column(name = "default_pickup_location")
    private String defaultPickupLocation;

    @Column(name = "default_delivery_location")
    private String defaultDeliveryLocation;

    private String preferences; // JSON or serialized preferences

    @Override
    public ProfileType getType() {
        return ProfileType.CUSTOMER;
    }
}
