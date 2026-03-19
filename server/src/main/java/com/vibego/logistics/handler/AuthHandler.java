package com.vibego.logistics.handler;

import com.vibego.logistics.dto.AddProfileRequestDto;
import com.vibego.logistics.dto.ApiResponse;
import com.vibego.logistics.dto.LoginRequestDto;
import com.vibego.logistics.dto.RegisterRequestDto;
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
 * Handler for authentication-related functional endpoints.
 */
@Component
@Slf4j
public class AuthHandler extends BaseHandler {

    private final UserService userService;

    public AuthHandler(Validator validator, UserService userService) {
        super(validator);
        this.userService = userService;
    }

    public Mono<ServerResponse> register(ServerRequest request) {
        log.info("[REGISTER] Processing registration request from {}", request.remoteAddress());
        return request.bodyToMono(RegisterRequestDto.class)
                .doOnNext(dto -> log.debug("[REGISTER] Received registration for username: {}", dto.getUsername()))
                .flatMap(this::validate)
                .flatMap(userService::register)
                .flatMap(user -> {
                    log.info("[REGISTER] Successfully registered user: {} with ID: {}", user.getUsername(), user.getId());
                    return ok().bodyValue(ApiResponse.success("User registered successfully", user));
                })
                .onErrorResume(e -> {
                    log.warn("[REGISTER] Registration failed: {}", e.getMessage());
                    return badRequest().bodyValue(ApiResponse.failure(e.getMessage(), null));
                });
    }

    public Mono<ServerResponse> login(ServerRequest request) {
        log.info("[LOGIN] Processing login request from {}", request.remoteAddress());
        return request.bodyToMono(LoginRequestDto.class)
                .doOnNext(dto -> log.debug("[LOGIN] Received login for username: {} with profile: {}", 
                        dto.getUsername(), dto.getProfileType()))
                .flatMap(this::validate)
                .flatMap(userService::login)
                .flatMap(response -> {
                    log.info("[LOGIN] Successful login for user: {} with profile: {}", 
                            response.getUsername(), response.getProfileType());
                    return ok().bodyValue(ApiResponse.success("Login successful", response));
                })
                .onErrorResume(e -> {
                    log.warn("[LOGIN] Login failed: {}", e.getMessage());
                    return badRequest().bodyValue(ApiResponse.failure(e.getMessage(), null));
                });
    }

    public Mono<ServerResponse> addProfile(ServerRequest request) {
        log.info("[ADD_PROFILE] Processing add profile request");
        return ReactiveSecurityContextHolder.getContext()
                .flatMap(ctx -> {
                    String userId = ((com.vibego.logistics.config.JwtAuthenticationFilter.JwtUserPrincipal)
                            ctx.getAuthentication().getPrincipal()).userId();
                    log.debug("[ADD_PROFILE] Adding profile for user ID: {}", userId);
                    return request.bodyToMono(AddProfileRequestDto.class)
                            .doOnNext(dto -> log.debug("[ADD_PROFILE] Profile type: {}", dto.getProfileType()))
                            .flatMap(this::validate)
                            .flatMap(req -> userService.addProfile(userId, req));
                })
                .flatMap(user -> {
                    log.info("[ADD_PROFILE] Successfully added profile for user: {}", user.getUsername());
                    return ok().bodyValue(ApiResponse.success("Profile added successfully", user));
                })
                .onErrorResume(e -> {
                    log.warn("[ADD_PROFILE] Add profile failed: {}", e.getMessage());
                    return badRequest().bodyValue(ApiResponse.failure(e.getMessage(), null));
                });
    }
}