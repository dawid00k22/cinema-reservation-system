package com.cinema.booking.domain;

import java.util.Objects;
import java.util.UUID;

/**
 * Value object representing a unique identifier for a Ticket.
 */
public final class TicketId {

    private final UUID value;

    public TicketId(UUID value) {
        this.value = Objects.requireNonNull(value, "TicketId value must not be null");
    }

    public static TicketId generate() {
        return new TicketId(UUID.randomUUID());
    }

    public UUID value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TicketId that)) return false;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return "TicketId{" + value + "}";
    }
}
