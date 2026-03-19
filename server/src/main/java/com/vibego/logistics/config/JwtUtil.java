package com.vibego.logistics.config;

import com.vibego.logistics.enums.ProfileType;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Utility class for JWT token generation and validation.
 * Includes user permissions and profile type in token claims.
 */
@Component
public class JwtUtil {

    private final SecretKey secretKey = Keys.hmacShaKeyFor("vibego-logistics-secret-key-32bytes-min".getBytes());

    private static final long TOKEN_VALIDITY = 1000 * 60 * 60 * 10; // 10 hours

    /**
     * Generates a JWT token with user information, permissions, and profile type.
     *
     * @param username     The username
     * @param userId       The user ID
     * @param permissions  The set of permissions for the user
     * @param profileType  The profile type being authenticated
     * @param profileTypes All profile types the user has
     * @return The generated JWT token
     */
    public String generateToken(String username, String userId, Set<String> permissions,
                                ProfileType profileType, Set<ProfileType> profileTypes) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("sub", username);
        claims.put("userId", userId);
        claims.put("scope", String.join(" ", permissions)); // Space-separated permissions
        claims.put("profileType", profileType.name());
        claims.put("profileTypes", profileTypes.stream().map(Enum::name).toList());

        return Jwts.builder()
                .claims(claims)
                .subject(username)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + TOKEN_VALIDITY))
                .signWith(secretKey)
                .compact();
    }

    /**
     * Extracts the username from the token.
     *
     * @param token The JWT token
     * @return The username
     */
    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    /**
     * Extracts the user ID from the token.
     *
     * @param token The JWT token
     * @return The user ID
     */
    public String extractUserId(String token) {
        return extractAllClaims(token).get("userId", String.class);
    }

    /**
     * Extracts the permissions (scope) from the token.
     *
     * @param token The JWT token
     * @return Set of permission strings
     */
    @SuppressWarnings("unchecked")
    public Set<String> extractPermissions(String token) {
        String scope = extractAllClaims(token).get("scope", String.class);
        if (scope == null || scope.isEmpty()) {
            return Set.of();
        }
        return Set.of(scope.split(" "));
    }

    /**
     * Extracts the current profile type from the token.
     *
     * @param token The JWT token
     * @return The ProfileType being authenticated
     */
    public ProfileType extractProfileType(String token) {
        String profileType = extractAllClaims(token).get("profileType", String.class);
        return profileType != null ? ProfileType.valueOf(profileType) : null;
    }

    /**
     * Extracts all profile types the user has from the token.
     *
     * @param token The JWT token
     * @return Set of ProfileTypes
     */
    @SuppressWarnings("unchecked")
    public Set<ProfileType> extractProfileTypes(String token) {
        List<String> types = extractAllClaims(token).get("profileTypes", List.class);
        if (types == null) {
            return Set.of();
        }
        return types.stream()
                .map(ProfileType::valueOf)
                .collect(java.util.stream.Collectors.toSet());
    }

    /**
     * Extracts all claims from the token.
     *
     * @param token The JWT token
     * @return The Claims object
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Validates the token against the expected username.
     *
     * @param token    The JWT token
     * @param username The expected username
     * @return true if the token is valid
     */
    public boolean validateToken(String token, String username) {
        return extractUsername(token).equals(username) && !isTokenExpired(token);
    }

    /**
     * Checks if the token has expired.
     *
     * @param token The JWT token
     * @return true if expired
     */
    private boolean isTokenExpired(String token) {
        return extractAllClaims(token).getExpiration().before(new Date());
    }
}

