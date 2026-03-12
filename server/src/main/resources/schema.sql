-- User accounts table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    first_name VARCHAR(255),
    last_name VARCHAR(255),
    phone VARCHAR(50),
    address VARCHAR(255),
    status VARCHAR(50) DEFAULT 'ACTIVE',
    current_latitude DOUBLE,
    current_longitude DOUBLE,
    location_updated_at TIMESTAMP,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(255),
    is_deleted BOOLEAN DEFAULT FALSE
);

-- Base user profiles table (for inheritance)
CREATE TABLE IF NOT EXISTS user_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    profile_type VARCHAR(50) NOT NULL,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(255),
    is_deleted BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Customer profiles table
CREATE TABLE IF NOT EXISTS customer_profiles (
    id BIGINT PRIMARY KEY,
    address VARCHAR(255),
    address_city VARCHAR(255),
    address_state VARCHAR(255),
    address_zip_code VARCHAR(50),
    default_pickup_location VARCHAR(255),
    default_delivery_location VARCHAR(255),
    preferences VARCHAR(1000),
    FOREIGN KEY (id) REFERENCES user_profiles(id)
);

-- Driver profiles table
CREATE TABLE IF NOT EXISTS driver_profiles (
    id BIGINT PRIMARY KEY,
    name VARCHAR(255),
    gender VARCHAR(50),
    dob DATE,
    address VARCHAR(255),
    address_city VARCHAR(255),
    address_state VARCHAR(255),
    identity_type VARCHAR(50),
    identity_number VARCHAR(255) UNIQUE NOT NULL,
    identity_verified BOOLEAN DEFAULT FALSE,
    address_verified BOOLEAN DEFAULT FALSE,
    education_level VARCHAR(255),
    education_verified BOOLEAN DEFAULT FALSE,
    phone VARCHAR(50),
    status VARCHAR(50) DEFAULT 'AVAILABLE',
    active_vehicle_id BIGINT,
    license_number VARCHAR(255),
    license_expiry DATE,
    license_verified BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (id) REFERENCES user_profiles(id)
);

-- Admin profiles table
CREATE TABLE IF NOT EXISTS admin_profiles (
    id BIGINT PRIMARY KEY,
    admin_level INTEGER DEFAULT 1,
    department VARCHAR(255),
    can_manage_users BOOLEAN DEFAULT TRUE,
    can_manage_drivers BOOLEAN DEFAULT TRUE,
    can_manage_vehicles BOOLEAN DEFAULT TRUE,
    can_view_reports BOOLEAN DEFAULT TRUE,
    can_manage_settings BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (id) REFERENCES user_profiles(id)
);

-- Vehicles table
CREATE TABLE IF NOT EXISTS vehicles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255),
    capacity DOUBLE,
    make VARCHAR(255),
    model VARCHAR(255),
    vehicle_year INTEGER,
    vehicle_condition VARCHAR(255),
    vehicle_type VARCHAR(50),
    status VARCHAR(50) DEFAULT 'AVAILABLE',
    current_latitude DOUBLE,
    current_longitude DOUBLE,
    location_updated_at TIMESTAMP,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(255),
    is_deleted BOOLEAN DEFAULT FALSE
);

-- Vehicle-Driver associations table
CREATE TABLE IF NOT EXISTS vehicle_drivers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vehicle_id BIGINT,
    driver_id BIGINT,
    status VARCHAR(50) DEFAULT 'AVAILABLE',
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(255),
    is_deleted BOOLEAN DEFAULT FALSE
);

-- Requests table
CREATE TABLE IF NOT EXISTS requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id VARCHAR(255),
    package_type VARCHAR(255),
    weight DOUBLE,
    fragility BOOLEAN,
    description VARCHAR(255),
    urgency VARCHAR(50),
    category VARCHAR(255),
    pickup_location VARCHAR(255),
    pickup_latitude DOUBLE,
    pickup_longitude DOUBLE,
    delivery_location VARCHAR(255),
    delivery_latitude DOUBLE,
    delivery_longitude DOUBLE,
    order_id BIGINT,
    status VARCHAR(50) DEFAULT 'PENDING',
    drivers_notified INTEGER DEFAULT 0,
    drivers_accepted INTEGER DEFAULT 0,
    drivers_found INTEGER DEFAULT 0,
    callback_url VARCHAR(255),
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(255),
    is_deleted BOOLEAN DEFAULT FALSE
);

-- Request notified drivers table
CREATE TABLE IF NOT EXISTS request_notified_drivers (
    request_id BIGINT NOT NULL,
    driver_id BIGINT
);

-- Orders table
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_id BIGINT,
    vehicle_id BIGINT,
    driver_id BIGINT,
    status VARCHAR(50) DEFAULT 'PENDING',
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(255),
    is_deleted BOOLEAN DEFAULT FALSE
);

-- Notifications table
CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    driver_id BIGINT,
    request_id BIGINT,
    message VARCHAR(255),
    notification_type VARCHAR(50),
    status VARCHAR(50) DEFAULT 'PENDING',
    expires_at TIMESTAMP,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(255),
    is_deleted BOOLEAN DEFAULT FALSE
);

-- Location records table
CREATE TABLE IF NOT EXISTS location_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    driver_id BIGINT,
    vehicle_id BIGINT,
    latitude DOUBLE,
    longitude DOUBLE,
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    deleted_at TIMESTAMP,
    deleted_by VARCHAR(255),
    is_deleted BOOLEAN DEFAULT FALSE
);

