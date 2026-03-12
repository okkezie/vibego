package com.vibego.logistics.security;

/**
 * Constants representing all permissions in the system.
 * These permissions are assigned to profiles and stored in JWT scope claims.
 */
public final class Permission {

    private Permission() {
        // Prevent instantiation
    }

    // User management permissions
    public static final String USER_READ = "user:read";
    public static final String USER_WRITE = "user:write";
    public static final String USER_DELETE = "user:delete";

    // Driver management permissions
    public static final String DRIVER_READ = "driver:read";
    public static final String DRIVER_WRITE = "driver:write";
    public static final String DRIVER_DELETE = "driver:delete";

    // Vehicle management permissions
    public static final String VEHICLE_READ = "vehicle:read";
    public static final String VEHICLE_WRITE = "vehicle:write";
    public static final String VEHICLE_DELETE = "vehicle:delete";

    // Order management permissions
    public static final String ORDER_READ = "order:read";
    public static final String ORDER_WRITE = "order:write";
    public static final String ORDER_CANCEL = "order:cancel";

    // Request management permissions
    public static final String REQUEST_READ = "request:read";
    public static final String REQUEST_WRITE = "request:write";
    public static final String REQUEST_CANCEL = "request:cancel";

    // Notification permissions
    public static final String NOTIFICATION_READ = "notification:read";
    public static final String NOTIFICATION_WRITE = "notification:write";

    // Location tracking permissions
    public static final String LOCATION_READ = "location:read";
    public static final String LOCATION_WRITE = "location:write";

    // Admin-only permissions
    public static final String ADMIN_ACCESS = "admin:access";
    public static final String PROFILE_MANAGE = "profile:manage";
    public static final String SYSTEM_CONFIG = "system:config";
}
