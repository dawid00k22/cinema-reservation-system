package com.cinema.identity.domain;

import java.time.Instant;
import java.util.Objects;

/**
 * Domain event emitted when a {@link UserAccount}'s password is successfully changed.
 *
 * <p>Requirements: 15.4
 */
public final class PasswordChanged {

    private final UserId userId;
    private final Instant changedAt;

    public PasswordChanged(UserId userId, Instant changedAt) {
        this.userId = Objects.requireNonNull(userId, "userId must not be null");
        this.changedAt = Objects.requireNonNull(changedAt, "changedAt must not be null");
    }

    public UserId userId() {
        return userId;
    }

    public Instant changedAt() {
        return changedAt;
    }

    @Override
    public String toString() {
        return "PasswordChanged[userId=" + userId + ", changedAt=" + changedAt + "]";
    }
}
