package com.vibego.logistics.controller;

import com.vibego.logistics.dto.AddProfileRequestDto;
import com.vibego.logistics.dto.ApiResponse;
import com.vibego.logistics.dto.AuthResponseDto;
import com.vibego.logistics.dto.LoginRequestDto;
import com.vibego.logistics.dto.RegisterRequestDto;
import com.vibego.logistics.model.User;
import com.vibego.logistics.security.Permission;
import com.vibego.logistics.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final UserService userService;

    /**
     * Registers a new user with the specified profile type.
     * The accountType in the request determines which profile to create.
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<User>> register(@Valid @RequestBody RegisterRequestDto request) {
        log.info("Received registration request for user: {} with account type: {}", 
                request.getUsername(), request.getAccountType());
        User saved = userService.register(request);
        return ResponseEntity.ok(ApiResponse.success("User registered successfully", saved));
    }

    /**
     * Authenticates a user with the specified profile type.
     * The profileType in the request determines which profile to authenticate as.
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponseDto>> login(@Valid @RequestBody LoginRequestDto request) {
        log.info("Received login attempt for username: {} with profile type: {}", 
                request.getUsername(), request.getProfileType());
        AuthResponseDto response = userService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    /**
     * Adds a new profile to an existing user.
     * Requires authentication and appropriate permissions.
     */
    @PostMapping("/profiles")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<User>> addProfile(
            @Valid @RequestBody AddProfileRequestDto request,
            @AuthenticationPrincipal Object principal) {
        log.info("Received request to add profile type: {}", request.getProfileType());
        
        // Get the current user ID from the principal
        Long userId = extractUserId(principal);
        User updated = userService.addProfile(userId, request);
        return ResponseEntity.ok(ApiResponse.success("Profile added successfully", updated));
    }

    /**
     * Extracts the user ID from the authentication principal.
     */
    private Long extractUserId(Object principal) {
        if (principal instanceof com.vibego.logistics.config.JwtRequestFilter.JwtUserPrincipal jwtPrincipal) {
            return jwtPrincipal.userId();
        }
        throw new RuntimeException("Unable to determine user ID from authentication");
    }
}

