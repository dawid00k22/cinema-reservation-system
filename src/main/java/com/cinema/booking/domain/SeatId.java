package com.cinema.booking.domain;

import java.util.Objects;
import java.util.UUID;

/**
 * Value object representing a unique identifier for a Seat in the Booking context.
 */
public final class SeatId {

    private final UUID value;

    public SeatId(UUID value) {
        this.value = Objects.requireNonNull(value, "SeatId value must not be null");
    }

    public static SeatId generate() {
        return new SeatId(UUID.randomUUID());
    }

    public UUID value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SeatId that)) return false;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return "SeatId{" + value + "}";
    }
}
