package com.cinema.identity.domain;

import com.cinema.shared.domain.ValidationException;

/**
 * Transient value object wrapping a plain-text password.
 *
 * <p>This object is <strong>never persisted</strong>. It exists only in memory
 * during the request lifecycle and is passed to {@link com.cinema.identity.application.PasswordHasherPort}
 * for hashing or verification.
 *
 * <p>A null value is rejected immediately to prevent null propagation into the domain.
 *
 * <p>Requirements: 1.5
 */
public final class PlainPassword {

    private final String value;

    public PlainPassword(String value) {
        if (value == null) {
            throw new ValidationException("Password must not be null");
        }
        this.value = value;
    }

    public String value() {
        return value;
    }

    @Override
    public String toString() {
        // Never expose plain-text password in logs/toString
        return "PlainPassword[REDACTED]";
    }
}
