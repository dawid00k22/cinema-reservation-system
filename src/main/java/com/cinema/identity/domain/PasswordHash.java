package com.cinema.identity.domain;

import java.util.Objects;

/**
 * Value object wrapping a bcrypt password hash string.
 *
 * <p>This is a pure wrapper — no validation is performed on the hash string itself.
 * The hash is produced by {@link com.cinema.identity.application.PasswordHasherPort}
 * and is never persisted as plain text.
 *
 * <p>Requirements: 1.5
 */
public final class PasswordHash {

    private final String value;

    public PasswordHash(String value) {
        this.value = Objects.requireNonNull(value, "PasswordHash value must not be null");
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PasswordHash that)) return false;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        // Never expose the hash value in logs/toString
        return "PasswordHash[REDACTED]";
    }
}
