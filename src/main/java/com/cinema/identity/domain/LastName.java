package com.cinema.identity.domain;

import com.cinema.shared.domain.ValidationException;

import java.util.Objects;

/**
 * Value object representing a user's last name.
 *
 * <p>Validation rules:
 * <ul>
 *   <li>Must not be null</li>
 *   <li>Must not be empty (blank is also rejected)</li>
 *   <li>Must not exceed 100 characters</li>
 * </ul>
 *
 * <p>Requirements: 3.1, 3.2
 */
public final class LastName {

    private static final int MAX_LENGTH = 100;

    private final String value;

    public LastName(String value) {
        if (value == null) {
            throw new ValidationException("Last name must not be null");
        }
        if (value.isBlank()) {
            throw new ValidationException("Last name must not be empty");
        }
        if (value.length() > MAX_LENGTH) {
            throw new ValidationException(
                "Last name must not exceed " + MAX_LENGTH + " characters, got: " + value.length());
        }
        this.value = value;
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LastName lastName)) return false;
        return Objects.equals(value, lastName.value);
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
