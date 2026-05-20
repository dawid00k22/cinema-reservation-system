package com.cinema.identity.infrastructure;

import com.cinema.identity.application.UserAccessData;
import com.cinema.identity.application.port.out.TokenProviderPort;
import com.cinema.identity.domain.AuthToken;
import com.cinema.identity.domain.UserId;
import com.cinema.identity.domain.UserRole;
import com.cinema.shared.domain.AuthenticationException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

/**
 * Infrastructure adapter implementing {@link TokenProviderPort} using JJWT 0.12.
 *
 * <p>Generates HS256-signed JWTs containing {@code sub} (UserId) and {@code role} (UserRole)
 * claims. Validates signature and expiry on parse.
 *
 * <p>Requirements: 2.1, 2.4, 2.5, 2.6
 */
@Component
public class JwtTokenProviderAdapter implements TokenProviderPort {

    private static final String CLAIM_ROLE = "role";

    @Value("${cinema.security.jwt.secret:test-secret-key-for-testing-only-32chars}")
    private String jwtSecret;

    @Value("${cinema.security.jwt.expiration-hours:1}")
    private long expirationHours;

    private SecretKey signingKey;

    @PostConstruct
    public void init() {
        // Ensure the key is at least 256 bits (32 bytes) for HS256
        byte[] keyBytes = jwtSecret.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            // Pad to 32 bytes if necessary (test scenarios with short secrets)
            byte[] padded = new byte[32];
            System.arraycopy(keyBytes, 0, padded, 0, keyBytes.length);
            keyBytes = padded;
        }
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
    }

    @Override
    public AuthToken generate(UserId userId, UserRole role) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(expirationHours * 3600L);

        String rawToken = Jwts.builder()
            .subject(userId.value().toString())
            .claim(CLAIM_ROLE, role.name())
            .issuedAt(Date.from(now))
            .expiration(Date.from(expiresAt))
            .signWith(signingKey)
            .compact();

        return new AuthToken(rawToken, userId, role, expiresAt);
    }

    @Override
    public UserAccessData validate(String rawToken) {
        try {
            Claims claims = Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(rawToken)
                .getPayload();

            UUID userId = UUID.fromString(claims.getSubject());
            UserRole role = UserRole.valueOf(claims.get(CLAIM_ROLE, String.class));

            return new UserAccessData(new UserId(userId), role);

        } catch (ExpiredJwtException e) {
            throw AuthenticationException.tokenExpired();
        } catch (JwtException | IllegalArgumentException e) {
            throw AuthenticationException.tokenInvalid();
        }
    }
}
