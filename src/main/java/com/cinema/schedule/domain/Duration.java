package com.cinema.schedule.domain;

import com.cinema.shared.domain.ValidationException;

import java.util.Objects;

/**
 * Value object representing a movie duration in minutes.
 * Must be between 1 and 600 minutes inclusive.
 */
public final class Duration {

    private final int minutes;

    public Duration(int minutes) {
        if (minutes < 1 || minutes > 600) {
            throw new ValidationException(
                "Duration must be between 1 and 600 minutes, got: " + minutes);
        }
        this.minutes = minutes;
    }

    public int minutes() {
        return minutes;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Duration that)) return false;
        return minutes == that.minutes;
    }

    @Override
    public int hashCode() {
        return Objects.hash(minutes);
    }

    @Override
    public String toString() {
        return minutes + " min";
    }
}
