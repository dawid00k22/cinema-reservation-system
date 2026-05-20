package com.cinema.booking.domain;

import com.cinema.schedule.domain.TicketType;
import com.cinema.shared.domain.Money;

import java.util.Objects;

/**
 * Entity representing a seat reserved within a Reservation.
 */
public class ReservedSeat {

    private final SeatId seatId;
    private final TicketType ticketType;
    private final Money finalPrice;

    public ReservedSeat(SeatId seatId, TicketType ticketType, Money finalPrice) {
        this.seatId = Objects.requireNonNull(seatId, "seatId must not be null");
        this.ticketType = Objects.requireNonNull(ticketType, "ticketType must not be null");
        this.finalPrice = Objects.requireNonNull(finalPrice, "finalPrice must not be null");
    }

    public SeatId getSeatId() {
        return seatId;
    }

    public TicketType getTicketType() {
        return ticketType;
    }

    public Money getFinalPrice() {
        return finalPrice;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ReservedSeat that)) return false;
        return Objects.equals(seatId, that.seatId)
            && ticketType == that.ticketType
            && Objects.equals(finalPrice, that.finalPrice);
    }

    @Override
    public int hashCode() {
        return Objects.hash(seatId, ticketType, finalPrice);
    }
}
