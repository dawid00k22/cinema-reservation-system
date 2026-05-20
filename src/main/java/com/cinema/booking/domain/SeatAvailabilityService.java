package com.cinema.booking.domain;

import java.util.HashSet;
import java.util.Set;

/**
 * Domain service that checks seat availability by computing the intersection
 * of requested seats with already-occupied seats.
 *
 * <p>Requirements: 8.1, 8.5
 */
public class SeatAvailabilityService {

    /**
     * Returns the set of seats from {@code requested} that are already occupied.
     * An empty result means all requested seats are available.
     *
     * @param requested       the seats the customer wants to reserve
     * @param alreadyOccupied the seats currently occupied for the screening
     * @return intersection — occupied seats from the requested set
     */
    public Set<SeatId> findOccupied(Set<SeatId> requested, Set<SeatId> alreadyOccupied) {
        Set<SeatId> occupied = new HashSet<>(requested);
        occupied.retainAll(alreadyOccupied);
        return occupied;
    }
}
