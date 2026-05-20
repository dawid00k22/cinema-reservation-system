package com.cinema.identity.domain;

import java.time.Instant;
import java.util.Objects;

/**
 * Domain event emitted when a new {@link UserAccount} is successfully created.
 *
 * <p>Requirements: 15.4
 */
public final class UserRegistered {

    private final UserId userId;
    private final Email email;
    private final Instant registeredAt;

    public UserRegistered(UserId userId, Email email, Instant registeredAt) {
        this.userId = Objects.requireNonNull(userId, "userId must not be null");
        this.email = Objects.requireNonNull(email, "email must not be null");
        this.registeredAt = Objects.requireNonNull(registeredAt, "registeredAt must not be null");
    }

    public UserId userId() {
        return userId;
    }

    public Email email() {
        return email;
    }

    public Instant registeredAt() {
        return registeredAt;
    }

    @Override
    public String toString() {
        return "UserRegistered[userId=" + userId + ", email=" + email
            + ", registeredAt=" + registeredAt + "]";
    }
}
