package com.vibego.logistics.handler;

import com.vibego.logistics.dto.ApiResponse;
import com.vibego.logistics.model.User;
import com.vibego.logistics.service.UserService;
import jakarta.validation.Validator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import static org.springframework.web.reactive.function.server.ServerResponse.badRequest;
import static org.springframework.web.reactive.function.server.ServerResponse.ok;

/**
 * Handler for user-related functional endpoints.
 */
@Component
@Slf4j
public class UserHandler extends BaseHandler {

    private final UserService userService;

    public UserHandler(Validator validator, UserService userService) {
        super(validator);
        this.userService = userService;
    }

    public Mono<ServerResponse> getUser(ServerRequest request) {
        String id = request.pathVariable("id");
        log.info("[GET_USER] Fetching user ID: {}", id);
        return userService.getUser(id)
                .flatMap(user -> {
                    log.debug("[GET_USER] Retrieved user ID: {} with username: {}", id, user.getUsername());
                    return ok().bodyValue(ApiResponse.success("User retrieved", user));
                })
                .onErrorResume(e -> {
                    log.warn("[GET_USER] User not found: {}", id);
                    return ServerResponse.notFound().build();
                });
    }

    public Mono<ServerResponse> getAllUsers(ServerRequest request) {
        log.info("[GET_ALL_USERS] Fetching all users");
        return userService.getAllUsers()
                .collectList()
                .flatMap(users -> {
                    log.info("[GET_ALL_USERS] Retrieved {} users", users.size());
                    return ok().bodyValue(ApiResponse.success("Users retrieved", users));
                });
    }

    public Mono<ServerResponse> updateUser(ServerRequest request) {
        String id = request.pathVariable("id");
        log.info("[UPDATE_USER] Processing update for user ID: {}", id);
        return request.bodyToMono(User.class)
                .flatMap(user -> {
                    if (user == null) {
                        log.warn("[UPDATE_USER] Request body is null for user ID: {}", id);
                        return Mono.error(new IllegalArgumentException("Request body is required"));
                    }
                    log.debug("[UPDATE_USER] Updating user ID: {} with data", id);
                    return userService.updateUser(id, user);
                })
                .flatMap(user -> {
                    log.info("[UPDATE_USER] Successfully updated user ID: {}", id);
                    return ok().bodyValue(ApiResponse.success("User updated", user));
                })
                .onErrorResume(e -> {
                    log.warn("[UPDATE_USER] Failed to update user ID: {} - {}", id, e.getMessage());
                    return badRequest().bodyValue(ApiResponse.failure(e.getMessage(), null));
                });
    }

    public Mono<ServerResponse> deleteUser(ServerRequest request) {
        String id = request.pathVariable("id");
        log.info("[DELETE_USER] Processing deletion for user ID: {}", id);
        // Get current user from security context for deletedBy
        return ReactiveSecurityContextHolder.getContext()
                .map(ctx -> {
                    var principal = (com.vibego.logistics.config.JwtAuthenticationFilter.JwtUserPrincipal)
                            ctx.getAuthentication().getPrincipal();
                    return principal.username();
                })
                .defaultIfEmpty("system")
                .flatMap(deletedBy -> {
                    log.debug("[DELETE_USER] Deleting user ID: {} by: {}", id, deletedBy);
                    return userService.deleteUser(id, deletedBy);
                })
                .then(Mono.defer(() -> {
                    log.info("[DELETE_USER] Successfully deleted user ID: {}", id);
                    return ok().bodyValue(ApiResponse.success("User deleted", null));
                }))
                .onErrorResume(e -> {
                    log.warn("[DELETE_USER] Failed to delete user ID: {} - {}", id, e.getMessage());
                    return badRequest().bodyValue(ApiResponse.failure(e.getMessage(), null));
                });
    }
}