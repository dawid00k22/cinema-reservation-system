package com.cinema.schedule.domain;

import java.util.Objects;
import java.util.UUID;

/**
 * Value object representing a unique identifier for a CinemaHall.
 */
public final class CinemaHallId {

    private final UUID value;

    public CinemaHallId(UUID value) {
        this.value = Objects.requireNonNull(value, "CinemaHallId value must not be null");
    }

    public static CinemaHallId generate() {
        return new CinemaHallId(UUID.randomUUID());
    }

    public UUID value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CinemaHallId that)) return false;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return "CinemaHallId{" + value + "}";
    }
}
