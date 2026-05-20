package com.cinema.schedule.domain;

import java.util.Objects;
import java.util.UUID;

/**
 * Value object representing a unique identifier for a Movie.
 */
public final class MovieId {

    private final UUID value;

    public MovieId(UUID value) {
        this.value = Objects.requireNonNull(value, "MovieId value must not be null");
    }

    public static MovieId generate() {
        return new MovieId(UUID.randomUUID());
    }

    public UUID value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MovieId movieId)) return false;
        return Objects.equals(value, movieId.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return "MovieId{" + value + "}";
    }
}
