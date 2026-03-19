package com.vibego.logistics.config;

import com.vibego.logistics.enums.ProfileType;
import lombok.RequiredArgsConstructor;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Reactive JWT authentication filter that extracts and validates JWT tokens from requests.
 * Populates the SecurityContext with user authorities based on JWT scope claims.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@RequiredArgsConstructor
public class JwtAuthenticationFilter implements WebFilter {

    private final JwtUtil jwtUtil;

    // Paths that should be excluded from JWT authentication
    private static final List<String> EXCLUDED_PATHS = Arrays.asList(
            "/api/auth/",
            "/swagger-ui",
            "/v3/api-docs",
            "/swagger-resources",
            "/webjars/",
            "/ws/",
            "/topic/",
            "/queue/",
            "/app/"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();

        // Skip JWT authentication for excluded paths
        if (isExcludedPath(path)) {
            return chain.filter(exchange);
        }

        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return chain.filter(exchange);
        }

        String jwt = authHeader.substring(7);
        String username = jwtUtil.extractUsername(jwt);

        if (username == null || !jwtUtil.validateToken(jwt, username)) {
            return chain.filter(exchange);
        }

        // Extract permissions from the token
        Set<String> permissions = jwtUtil.extractPermissions(jwt);

        // Extract profile type
        ProfileType profileType = jwtUtil.extractProfileType(jwt);

        // Extract user ID
        String userId = jwtUtil.extractUserId(jwt);

        // Convert permissions to GrantedAuthorities
        Set<SimpleGrantedAuthority> authorities = permissions.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toSet());

        // Add profile type as an authority for role-based checks
        if (profileType != null) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + profileType.name()));
        }

        // Create authentication token with authorities
        JwtUserPrincipal principal = new JwtUserPrincipal(username, userId, profileType, permissions);
        Authentication authentication = new UsernamePasswordAuthenticationToken(principal, null, authorities);
        SecurityContext context = new SecurityContextImpl(authentication);

        return chain.filter(exchange)
                .contextWrite(org.springframework.security.core.context.ReactiveSecurityContextHolder.withSecurityContext(Mono.just(context)));
    }

    private boolean isExcludedPath(String path) {
        return EXCLUDED_PATHS.stream().anyMatch(path::startsWith);
    }

    /**
     * Principal class that holds JWT user information.
     */
    public record JwtUserPrincipal(
            String username,
            String userId,
            ProfileType profileType,
            Set<String> permissions
    ) {
        public boolean hasPermission(String permission) {
            return permissions.contains(permission);
        }

        public boolean hasProfileType(ProfileType type) {
            return profileType == type;
        }
    }
}