package com.cinema.schedule.domain;

import com.cinema.shared.domain.ValidationException;

import java.util.Objects;

/**
 * Value object representing a movie title.
 * Must be non-empty and at most 255 characters.
 */
public final class MovieTitle {

    private final String value;

    public MovieTitle(String value) {
        Objects.requireNonNull(value, "MovieTitle must not be null");
        if (value.isBlank()) {
            throw new ValidationException("Movie title must not be empty");
        }
        if (value.length() > 255) {
            throw new ValidationException("Movie title must not exceed 255 characters, got: " + value.length());
        }
        this.value = value;
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MovieTitle that)) return false;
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
