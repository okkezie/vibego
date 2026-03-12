package com.vibego.logistics.controller;

import com.vibego.logistics.config.JwtRequestFilter;
import com.vibego.logistics.dto.ApiResponse;
import com.vibego.logistics.dto.RegisterRequestDto;
import com.vibego.logistics.enums.ProfileType;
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

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserService userService;

    @PostMapping
    @PreAuthorize("hasAuthority('" + Permission.USER_WRITE + "') or hasAuthority('" + Permission.ADMIN_ACCESS + "')")
    public ResponseEntity<ApiResponse<User>> createUser(@Valid @RequestBody User user) {
        log.info("Received request to create user: {}", user.getUsername());
        // Note: This is a simplified endpoint; use /api/auth/register for proper registration
        throw new RuntimeException("Please use /api/auth/register for user registration");
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('" + Permission.USER_READ + "') or #id == authentication.principal.userId")
    public ResponseEntity<ApiResponse<User>> getUser(@PathVariable Long id) {
        log.info("Received request for user details ID: {}", id);
        User user = userService.getUser(id);
        return ResponseEntity.ok(ApiResponse.success("User retrieved", user));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('" + Permission.USER_READ + "') or hasAuthority('" + Permission.ADMIN_ACCESS + "')")
    public ResponseEntity<ApiResponse<List<User>>> getAllUsers() {
        log.info("Received request for all users");
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success("Users retrieved", users));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('" + Permission.USER_WRITE + "') or #id == authentication.principal.userId")
    public ResponseEntity<ApiResponse<User>> updateUser(
            @PathVariable Long id, 
            @RequestBody User user,
            @AuthenticationPrincipal JwtRequestFilter.JwtUserPrincipal principal) {
        log.info("Received request to update user ID: {}", id);
        User updated = userService.updateUser(id, user);
        return ResponseEntity.ok(ApiResponse.success("User updated", updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('" + Permission.USER_DELETE + "') or hasAuthority('" + Permission.ADMIN_ACCESS + "')")
    public ResponseEntity<ApiResponse<Void>> deleteUser(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtRequestFilter.JwtUserPrincipal principal) {
        log.info("Received request to delete user ID: {}", id);
        String deletedBy = principal != null ? principal.username() : "system";
        userService.deleteUser(id, deletedBy);
        return ResponseEntity.ok(ApiResponse.success("User deleted", null));
    }
}

