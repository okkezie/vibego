package com.vibego.logistics.security;

import com.vibego.logistics.enums.ProfileType;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Provides default permission sets for each profile type.
 */
@Component
public class PermissionSet {

    private static final Map<ProfileType, Set<String>> PROFILE_PERMISSIONS = new EnumMap<>(ProfileType.class);

    static {
        // Customer permissions - can create requests, view their own orders, manage their profile
        PROFILE_PERMISSIONS.put(ProfileType.CUSTOMER, Set.of(
                Permission.USER_READ,
                Permission.REQUEST_READ,
                Permission.REQUEST_WRITE,
                Permission.REQUEST_CANCEL,
                Permission.ORDER_READ,
                Permission.NOTIFICATION_READ,
                Permission.LOCATION_READ
        ));

        // Driver permissions - can manage orders assigned to them, update location, view requests
        PROFILE_PERMISSIONS.put(ProfileType.DRIVER, Set.of(
                Permission.USER_READ,
                Permission.DRIVER_READ,
                Permission.DRIVER_WRITE,
                Permission.VEHICLE_READ,
                Permission.ORDER_READ,
                Permission.ORDER_WRITE,
                Permission.ORDER_CANCEL,
                Permission.REQUEST_READ,
                Permission.NOTIFICATION_READ,
                Permission.NOTIFICATION_WRITE,
                Permission.LOCATION_READ,
                Permission.LOCATION_WRITE
        ));

        // Admin permissions - full access to everything
        PROFILE_PERMISSIONS.put(ProfileType.ADMIN, Set.of(
                Permission.USER_READ,
                Permission.USER_WRITE,
                Permission.USER_DELETE,
                Permission.DRIVER_READ,
                Permission.DRIVER_WRITE,
                Permission.DRIVER_DELETE,
                Permission.VEHICLE_READ,
                Permission.VEHICLE_WRITE,
                Permission.VEHICLE_DELETE,
                Permission.ORDER_READ,
                Permission.ORDER_WRITE,
                Permission.ORDER_CANCEL,
                Permission.REQUEST_READ,
                Permission.REQUEST_WRITE,
                Permission.REQUEST_CANCEL,
                Permission.NOTIFICATION_READ,
                Permission.NOTIFICATION_WRITE,
                Permission.LOCATION_READ,
                Permission.LOCATION_WRITE,
                Permission.ADMIN_ACCESS,
                Permission.PROFILE_MANAGE,
                Permission.SYSTEM_CONFIG
        ));
    }

    /**
     * Gets the default permissions for a given profile type.
     *
     * @param profileType The profile type
     * @return An unmodifiable set of permission strings
     */
    public Set<String> getPermissionsForProfile(ProfileType profileType) {
        return Collections.unmodifiableSet(
                PROFILE_PERMISSIONS.getOrDefault(profileType, Collections.emptySet())
        );
    }

    /**
     * Gets all permissions for multiple profile types.
     *
     * @param profileTypes The set of profile types
     * @return A combined set of all permissions
     */
    public Set<String> getPermissionsForProfiles(Set<ProfileType> profileTypes) {
        Set<String> allPermissions = new HashSet<>();
        for (ProfileType type : profileTypes) {
            allPermissions.addAll(getPermissionsForProfile(type));
        }
        return allPermissions;
    }

    /**
     * Checks if a profile type has a specific permission.
     *
     * @param profileType The profile type
     * @param permission  The permission to check
     * @return true if the profile has the permission
     */
    public boolean hasPermission(ProfileType profileType, String permission) {
        return PROFILE_PERMISSIONS.getOrDefault(profileType, Collections.emptySet())
                .contains(permission);
    }
}
