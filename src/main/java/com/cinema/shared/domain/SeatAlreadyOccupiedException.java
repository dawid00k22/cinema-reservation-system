package com.cinema.shared.domain;

import java.util.List;

/**
 * Thrown when one or more seats are already occupied at the time of reservation creation.
 * Sub-type of {@link ConflictException}. Maps to HTTP 409 Conflict.
 */
public class SeatAlreadyOccupiedException extends ConflictException {

    private final List<String> occupiedSeatIds;

    public SeatAlreadyOccupiedException(List<String> occupiedSeatIds) {
        super("The following seats are already occupied: " + occupiedSeatIds);
        this.occupiedSeatIds = List.copyOf(occupiedSeatIds);
    }

    public SeatAlreadyOccupiedException(String seatId) {
        this(List.of(seatId));
    }

    public List<String> getOccupiedSeatIds() {
        return occupiedSeatIds;
    }
}
