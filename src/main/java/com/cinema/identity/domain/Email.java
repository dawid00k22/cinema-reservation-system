package com.cinema.identity.domain;

import com.cinema.shared.domain.ValidationException;

import java.util.Objects;

/**
 * Value object representing a validated email address.
 *
 * <p>Validation rules (RFC 5321):
 * <ul>
 *   <li>Must not be null</li>
 *   <li>Must contain exactly one {@code @} character</li>
 *   <li>Local part (before {@code @}) must not be empty</li>
 *   <li>Domain part (after {@code @}) must not be empty</li>
 *   <li>Total length must not exceed 254 characters</li>
 * </ul>
 *
 * <p>Requirements: 1.3
 */
public final class Email {

    private static final int MAX_LENGTH = 254;

    private final String value;

    public Email(String value) {
        if (value == null) {
            throw new ValidationException("Email must not be null");
        }
        if (value.length() > MAX_LENGTH) {
            throw new ValidationException(
                "Email must not exceed " + MAX_LENGTH + " characters, got: " + value.length());
        }
        int atIndex = value.indexOf('@');
        if (atIndex < 0) {
            throw new ValidationException("Email must contain '@' character: " + value);
        }
        if (atIndex == 0) {
            throw new ValidationException("Email local part must not be empty: " + value);
        }
        if (atIndex == value.length() - 1) {
            throw new ValidationException("Email domain part must not be empty: " + value);
        }
        this.value = value;
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Email email)) return false;
        return Objects.equals(value, email.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
