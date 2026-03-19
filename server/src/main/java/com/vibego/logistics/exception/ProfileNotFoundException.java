package com.vibego.logistics.exception;

import com.vibego.logistics.enums.ProfileType;

/**
 * Exception thrown when a user doesn't have a required profile.
 */
public class ProfileNotFoundException extends RuntimeException {
    
    public ProfileNotFoundException(ProfileType profileType) {
        super("User does not have a " + profileType.name() + " profile");
    }

    public ProfileNotFoundException(String message) {
        super(message);
    }
}
