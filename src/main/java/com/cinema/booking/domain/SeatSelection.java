package com.cinema.booking.domain;

import com.cinema.schedule.domain.TicketType;

import java.util.Objects;

/**
 * Value object representing a customer's seat selection with ticket type.
 */
public record SeatSelection(SeatId seatId, TicketType ticketType) {

    public SeatSelection {
        Objects.requireNonNull(seatId, "seatId must not be null");
        Objects.requireNonNull(ticketType, "ticketType must not be null");
    }
}
