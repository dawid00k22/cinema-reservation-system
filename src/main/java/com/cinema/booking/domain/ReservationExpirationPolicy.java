package com.cinema.booking.domain;

import java.time.Instant;

/**
 * Domain service that determines whether a reservation has expired.
 *
 * <p>Requirements: 8.4, 9.1
 */
public class ReservationExpirationPolicy {

    /**
     * Returns true if the reservation's expiration time has passed.
     *
     * @param reservation the reservation to check
     * @param now         the current instant
     * @return true if now is after the reservation's expiresAt
     */
    public boolean isExpired(Reservation reservation, Instant now) {
        return reservation.isExpired(now);
    }
}
