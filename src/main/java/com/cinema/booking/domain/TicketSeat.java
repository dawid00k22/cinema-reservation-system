package com.cinema.booking.domain;

import com.cinema.schedule.domain.TicketType;
import com.cinema.shared.domain.Money;

import java.util.Objects;

/**
 * Entity representing a seat on a Ticket, with full seat details.
 */
public class TicketSeat {

    private final SeatId seatId;
    private final String rowLabel;
    private final int seatNumber;
    private final TicketType ticketType;
    private final Money finalPrice;

    public TicketSeat(SeatId seatId, String rowLabel, int seatNumber,
                      TicketType ticketType, Money finalPrice) {
        this.seatId = Objects.requireNonNull(seatId, "seatId must not be null");
        this.rowLabel = Objects.requireNonNull(rowLabel, "rowLabel must not be null");
        this.seatNumber = seatNumber;
        this.ticketType = Objects.requireNonNull(ticketType, "ticketType must not be null");
        this.finalPrice = Objects.requireNonNull(finalPrice, "finalPrice must not be null");
    }

    public SeatId getSeatId() {
        return seatId;
    }

    public String getRowLabel() {
        return rowLabel;
    }

    public int getSeatNumber() {
        return seatNumber;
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
        if (!(o instanceof TicketSeat that)) return false;
        return seatNumber == that.seatNumber
            && Objects.equals(seatId, that.seatId)
            && Objects.equals(rowLabel, that.rowLabel)
            && ticketType == that.ticketType
            && Objects.equals(finalPrice, that.finalPrice);
    }

    @Override
    public int hashCode() {
        return Objects.hash(seatId, rowLabel, seatNumber, ticketType, finalPrice);
    }
}
