package com.cinema.schedule.domain;

import com.cinema.shared.domain.ValidationException;

import java.util.Objects;

/**
 * Value object representing a movie description.
 * Must be non-empty and at most 2000 characters.
 */
public final class MovieDescription {

    private final String value;

    public MovieDescription(String value) {
        Objects.requireNonNull(value, "MovieDescription must not be null");
        if (value.isBlank()) {
            throw new ValidationException("Movie description must not be empty");
        }
        if (value.length() > 2000) {
            throw new ValidationException("Movie description must not exceed 2000 characters, got: " + value.length());
        }
        this.value = value;
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MovieDescription that)) return false;
        return Objects.equals(value, that.value);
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
