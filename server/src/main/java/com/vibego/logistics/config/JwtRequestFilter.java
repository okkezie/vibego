package com.vibego.logistics.config;

import com.vibego.logistics.enums.ProfileType;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * JWT authentication filter that extracts and validates JWT tokens from requests.
 * Populates the SecurityContext with user authorities based on JWT scope claims.
 */
@Component
@RequiredArgsConstructor
public class JwtRequestFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        final String authorizationHeader = request.getHeader("Authorization");

        String username = null;
        String jwt = null;

        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            jwt = authorizationHeader.substring(7);
            username = jwtUtil.extractUsername(jwt);
        }

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            if (jwtUtil.validateToken(jwt, username)) {
                // Extract permissions from the token
                Set<String> permissions = jwtUtil.extractPermissions(jwt);
                
                // Extract profile type
                ProfileType profileType = jwtUtil.extractProfileType(jwt);
                
                // Extract user ID
                Long userId = jwtUtil.extractUserId(jwt);

                // Convert permissions to GrantedAuthorities
                Set<SimpleGrantedAuthority> authorities = permissions.stream()
                        .map(SimpleGrantedAuthority::new)
                        .collect(Collectors.toSet());

                // Add profile type as an authority for role-based checks
                if (profileType != null) {
                    authorities.add(new SimpleGrantedAuthority("ROLE_" + profileType.name()));
                }

                // Create authentication token with authorities
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        new JwtUserPrincipal(username, userId, profileType, permissions),
                        null,
                        authorities);
                
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        chain.doFilter(request, response);
    }

    /**
     * Principal class that holds JWT user information.
     */
    public record JwtUserPrincipal(
            String username,
            Long userId,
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

