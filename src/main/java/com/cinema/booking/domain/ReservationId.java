package com.cinema.booking.domain;

import java.util.Objects;
import java.util.UUID;

/**
 * Value object representing a unique identifier for a Reservation.
 */
public final class ReservationId {

    private final UUID value;

    public ReservationId(UUID value) {
        this.value = Objects.requireNonNull(value, "ReservationId value must not be null");
    }

    public static ReservationId generate() {
        return new ReservationId(UUID.randomUUID());
    }

    public UUID value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ReservationId that)) return false;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return "ReservationId{" + value + "}";
    }
}
