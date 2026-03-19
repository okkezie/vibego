package com.vibego.logistics.service;

import com.vibego.logistics.config.JwtUtil;
import com.vibego.logistics.dto.AddProfileRequestDto;
import com.vibego.logistics.dto.AuthResponseDto;
import com.vibego.logistics.dto.LoginRequestDto;
import com.vibego.logistics.dto.RegisterRequestDto;
import com.vibego.logistics.enums.DriverStatus;
import com.vibego.logistics.enums.ProfileType;
import com.vibego.logistics.enums.UserStatus;
import com.vibego.logistics.exception.*;
import com.vibego.logistics.model.*;
import com.vibego.logistics.repository.UserRepository;
import com.vibego.logistics.repository.VehicleDriverRepository;
import com.vibego.logistics.security.PermissionSet;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final VehicleDriverRepository vehicleDriverRepository;
    private final PermissionSet permissionSet;

    /**
     * Registers a new user with the specified profile type.
     *
     * @param request The registration request containing user and profile details
     * @return The created user
     */
    public Mono<User> register(RegisterRequestDto request) {
        log.info("Processing registration for username: {} with account type: {}",
                request.getUsername(), request.getAccountType());

        // Check for existing username
        return userRepository.findByUsername(request.getUsername())
                .flatMap(existing -> Mono.<User>error(new DuplicateResourceException("Username already exists")))
                .switchIfEmpty(Mono.defer(() -> userRepository.findByEmail(request.getEmail())))
                .flatMap(existing -> Mono.<User>error(new DuplicateResourceException("Email already exists")))
                .switchIfEmpty(Mono.defer(() -> {
                    // Validate profile-specific fields
                    validateProfileFields(request);

                    // Create user
                    User user = User.builder()
                            .username(request.getUsername())
                            .password(passwordEncoder.encode(request.getPassword()))
                            .email(request.getEmail())
                            .firstName(request.getFirstName())
                            .lastName(request.getLastName())
                            .phone(request.getPhone())
                            .address(request.getAddress())
                            .status(UserStatus.ACTIVE)
                            .build();

                    // Create profile based on account type
                    UserProfile profile = createProfile(request);
                    user.addProfile(profile);

                    return userRepository.save(user);
                }))
                .doOnNext(saved -> log.info("Successfully registered user ID: {} with profile type: {}",
                        saved.getId(), request.getAccountType()));
    }

    /**
     * Authenticates a user with the specified profile type.
     *
     * @param request The login request containing credentials and profile type
     * @return Authentication response with JWT token and user info
     */
    public Mono<AuthResponseDto> login(LoginRequestDto request) {
        log.info("Processing login attempt for username: {} with profile type: {}",
                request.getUsername(), request.getProfileType());

        return userRepository.findByUsername(request.getUsername())
                .switchIfEmpty(Mono.error(new AuthenticationException("Invalid username or password")))
                .flatMap(user -> {
                    if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                        log.warn("Failed login attempt for username: {}", request.getUsername());
                        return Mono.error(new AuthenticationException("Invalid username or password"));
                    }

                    if (!user.isActive()) {
                        log.warn("Login attempt for inactive user: {}", request.getUsername());
                        return Mono.error(new AuthenticationException("User account is not active"));
                    }

                    // Check if user has the requested profile type
                    if (!user.hasProfileType(request.getProfileType())) {
                        log.warn("User {} does not have profile type: {}", request.getUsername(), request.getProfileType());
                        return Mono.error(new ProfileNotFoundException(request.getProfileType()));
                    }

                    // Get permissions for the authenticating profile
                    Set<String> permissions = permissionSet.getPermissionsForProfile(request.getProfileType());
                    Set<ProfileType> profileTypes = user.getProfileTypes();

                    // Generate JWT token
                    String token = jwtUtil.generateToken(
                            user.getUsername(),
                            user.getId(),
                            permissions,
                            request.getProfileType(),
                            profileTypes
                    );

                    // Handle vehicle selection for drivers
                    Mono<String> vehicleIdMono = Mono.just("");
                    if (request.getProfileType() == ProfileType.DRIVER) {
                        vehicleIdMono = resolveVehicleIdForLogin(user, request.getVehicleId());
                    }

                    return vehicleIdMono.map(vehicleId -> {
                        log.info("Successful login for user: {} with profile: {}", user.getUsername(), request.getProfileType());

                        return AuthResponseDto.builder()
                                .token(token)
                                .username(user.getUsername())
                                .userId(user.getId())
                                .profileType(request.getProfileType())
                                .availableProfileTypes(profileTypes)
                                .permissions(permissions)
                                .vehicleId(vehicleId)
                                .build();
                    });
                });
    }

    /**
     * Adds a new profile to an existing user.
     *
     * @param userId  The user ID
     * @param request The profile addition request
     * @return The updated user
     */
    public Mono<User> addProfile(String userId, AddProfileRequestDto request) {
        log.info("Adding profile type {} to user ID: {}", request.getProfileType(), userId);

        return getUser(userId)
                .flatMap(user -> {
                    // Check if user already has this profile type
                    if (user.hasProfileType(request.getProfileType())) {
                        return Mono.error(new DuplicateResourceException("User already has a " + request.getProfileType() + " profile"));
                    }

                    // Create and add the profile
                    UserProfile profile = createProfileFromAddRequest(request);
                    user.addProfile(profile);

                    return userRepository.save(user);
                })
                .doOnNext(saved -> log.info("Successfully added profile type {} to user ID: {}", request.getProfileType(), userId));
    }

    /**
     * Gets a user by ID.
     *
     * @param id The user ID
     * @return The user
     */
    public Mono<User> getUser(String id) {
        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("User not found with ID: " + id)));
    }

    /**
     * Gets all users.
     *
     * @return Flux of all users
     */
    public Flux<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Updates a user.
     *
     * @param id   The user ID
     * @param user The updated user data
     * @return The updated user
     */
    public Mono<User> updateUser(String id, User user) {
        return getUser(id)
                .flatMap(existing -> {
                    Mono<User> checkUsername = Mono.just(existing);
                    if (user.getUsername() != null && !user.getUsername().equals(existing.getUsername())) {
                        checkUsername = userRepository.findByUsername(user.getUsername())
                                .flatMap(found -> Mono.<User>error(new DuplicateResourceException("Username already exists")))
                                .switchIfEmpty(Mono.just(existing))
                                .map(u -> {
                                    existing.setUsername(user.getUsername());
                                    return existing;
                                });
                    }

                    return checkUsername.flatMap(e -> {
                        if (user.getEmail() != null && !user.getEmail().equals(e.getEmail())) {
                            return userRepository.findByEmail(user.getEmail())
                                    .flatMap(found -> Mono.<User>error(new DuplicateResourceException("Email already exists")))
                                    .switchIfEmpty(Mono.just(e))
                                    .map(u -> {
                                        e.setEmail(user.getEmail());
                                        return e;
                                    });
                        }
                        return Mono.just(e);
                    });
                })
                .flatMap(existing -> {
                    if (user.getPassword() != null && !user.getPassword().isBlank()) {
                        existing.setPassword(passwordEncoder.encode(user.getPassword()));
                    }

                    if (user.getFirstName() != null) {
                        existing.setFirstName(user.getFirstName());
                    }
                    if (user.getLastName() != null) {
                        existing.setLastName(user.getLastName());
                    }
                    if (user.getPhone() != null) {
                        existing.setPhone(user.getPhone());
                    }
                    if (user.getAddress() != null) {
                        existing.setAddress(user.getAddress());
                    }
                    if (user.getStatus() != null) {
                        existing.setStatus(user.getStatus());
                    }

                    return userRepository.save(existing);
                });
    }

    /**
     * Soft deletes a user.
     *
     * @param id        The user ID
     * @param deletedBy The username of the user performing the deletion
     */
    public Mono<Void> deleteUser(String id, String deletedBy) {
        return getUser(id)
                .flatMap(user -> {
                    user.softDelete(deletedBy);
                    return userRepository.save(user);
                })
                .doOnNext(u -> log.info("Soft deleted user ID: {} by: {}", id, deletedBy))
                .then();
    }

    /**
     * Validates profile-specific fields in the registration request.
     */
    private void validateProfileFields(RegisterRequestDto request) {
        if (request.getAccountType() == ProfileType.DRIVER) {
            if (request.getIdentityNumber() == null || request.getIdentityNumber().isBlank()) {
                throw new RuntimeException("Identity number is required for driver registration");
            }
        }
    }

    /**
     * Creates a profile based on the registration request.
     */
    private UserProfile createProfile(RegisterRequestDto request) {
        return switch (request.getAccountType()) {
            case CUSTOMER -> CustomerProfile.builder()
                    .address(request.getAddress())
                    .addressCity(request.getAddressCity())
                    .addressState(request.getAddressState())
                    .addressZipCode(request.getAddressZipCode())
                    .defaultPickupLocation(request.getDefaultPickupLocation())
                    .defaultDeliveryLocation(request.getDefaultDeliveryLocation())
                    .build();

            case DRIVER -> DriverProfile.builder()
                    .name(request.getName() != null ? request.getName() :
                            request.getFirstName() + " " + request.getLastName())
                    .gender(request.getGender())
                    .dob(parseDate(request.getDob()))
                    .address(request.getAddress())
                    .addressCity(request.getAddressCity())
                    .addressState(request.getAddressState())
                    .identityType(request.getIdentityType())
                    .identityNumber(request.getIdentityNumber())
                    .educationLevel(request.getEducationLevel())
                    .licenseNumber(request.getLicenseNumber())
                    .licenseExpiry(parseDate(request.getLicenseExpiry()))
                    .status(DriverStatus.AVAILABLE)
                    .build();

            case ADMIN -> AdminProfile.builder()
                    .adminLevel(request.getAdminLevel() != null ? request.getAdminLevel() : 1)
                    .department(request.getDepartment())
                    .build();
        };
    }

    /**
     * Creates a profile from an add profile request.
     */
    private UserProfile createProfileFromAddRequest(AddProfileRequestDto request) {
        return switch (request.getProfileType()) {
            case CUSTOMER -> CustomerProfile.builder()
                    .address(request.getAddress())
                    .addressCity(request.getAddressCity())
                    .addressState(request.getAddressState())
                    .addressZipCode(request.getAddressZipCode())
                    .defaultPickupLocation(request.getDefaultPickupLocation())
                    .defaultDeliveryLocation(request.getDefaultDeliveryLocation())
                    .build();

            case DRIVER -> DriverProfile.builder()
                    .name(request.getName())
                    .gender(request.getGender())
                    .dob(parseDate(request.getDob()))
                    .address(request.getAddress())
                    .addressCity(request.getAddressCity())
                    .addressState(request.getAddressState())
                    .identityType(request.getIdentityType())
                    .identityNumber(request.getIdentityNumber())
                    .educationLevel(request.getEducationLevel())
                    .phone(request.getPhone())
                    .licenseNumber(request.getLicenseNumber())
                    .licenseExpiry(parseDate(request.getLicenseExpiry()))
                    .status(DriverStatus.AVAILABLE)
                    .build();

            case ADMIN -> AdminProfile.builder()
                    .adminLevel(request.getAdminLevel() != null ? request.getAdminLevel() : 1)
                    .department(request.getDepartment())
                    .build();
        };
    }

    /**
     * Parses a date string.
     */
    private LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException e) {
            log.warn("Failed to parse date: {}", dateStr);
            return null;
        }
    }

    /**
     * Resolves the vehicle ID for a driver login.
     */
    private Mono<String> resolveVehicleIdForLogin(User user, String requestedVehicleId) {
        DriverProfile driverProfile = user.getProfile(ProfileType.DRIVER);
        if (driverProfile == null) {
            return Mono.just("");
        }

        String driverId = driverProfile.getId();

        if (requestedVehicleId != null && !requestedVehicleId.isBlank()) {
            return vehicleDriverRepository.findByDriverIdAndStatus(driverId, DriverStatus.AVAILABLE)
                    .filter(vd -> vd.getVehicleId().equals(requestedVehicleId))
                    .hasElements()
                    .flatMap(hasElements -> {
                        if (!hasElements) {
                            return Mono.error(new RuntimeException("Selected vehicle is not assigned to this driver"));
                        }
                        driverProfile.setActiveVehicleId(requestedVehicleId);
                        return userRepository.save(user).thenReturn(requestedVehicleId);
                    });
        } else {
            return vehicleDriverRepository.findByDriverIdAndStatus(driverId, DriverStatus.AVAILABLE)
                    .take(1)
                    .map(VehicleDriver::getVehicleId)
                    .singleOrEmpty()
                    .flatMap(vehicleId -> {
                        driverProfile.setActiveVehicleId(vehicleId);
                        return userRepository.save(user).thenReturn(vehicleId);
                    })
                    .defaultIfEmpty("");
        }
    }
}


