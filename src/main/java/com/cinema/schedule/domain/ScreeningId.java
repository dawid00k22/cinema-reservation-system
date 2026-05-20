package com.cinema.schedule.domain;

import java.util.Objects;
import java.util.UUID;

/**
 * Value object representing a unique identifier for a Screening.
 */
public final class ScreeningId {

    private final UUID value;

    public ScreeningId(UUID value) {
        this.value = Objects.requireNonNull(value, "ScreeningId value must not be null");
    }

    public static ScreeningId generate() {
        return new ScreeningId(UUID.randomUUID());
    }

    public UUID value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ScreeningId that)) return false;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return "ScreeningId{" + value + "}";
    }
}
