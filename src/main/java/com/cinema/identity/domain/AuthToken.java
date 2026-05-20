package com.cinema.identity.domain;

import java.time.Instant;
import java.util.Objects;

/**
 * Value object representing a signed JWT authentication token.
 *
 * <p>Carries the raw JWT string together with the embedded claims
 * ({@link UserId}, {@link UserRole}, expiry) so callers do not need to
 * re-parse the token to access these values.
 *
 * <p>Requirements: 2.1, 2.4
 */
public final class AuthToken {

    private final String rawToken;
    private final UserId userId;
    private final UserRole userRole;
    private final Instant expiresAt;

    public AuthToken(String rawToken, UserId userId, UserRole userRole, Instant expiresAt) {
        this.rawToken = Objects.requireNonNull(rawToken, "rawToken must not be null");
        this.userId = Objects.requireNonNull(userId, "userId must not be null");
        this.userRole = Objects.requireNonNull(userRole, "userRole must not be null");
        this.expiresAt = Objects.requireNonNull(expiresAt, "expiresAt must not be null");
    }

    public String rawToken() {
        return rawToken;
    }

    public UserId userId() {
        return userId;
    }

    public UserRole userRole() {
        return userRole;
    }

    public Instant expiresAt() {
        return expiresAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AuthToken authToken)) return false;
        return Objects.equals(rawToken, authToken.rawToken)
            && Objects.equals(userId, authToken.userId)
            && Objects.equals(userRole, authToken.userRole)
            && Objects.equals(expiresAt, authToken.expiresAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rawToken, userId, userRole, expiresAt);
    }

    @Override
    public String toString() {
        return "AuthToken[userId=" + userId + ", role=" + userRole + ", expiresAt=" + expiresAt + "]";
    }
}
