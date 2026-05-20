package com.cinema.shared.domain;

/**
 * Thrown when a reservation cannot be cancelled due to its current status.
 * Sub-type of {@link ConflictException}. Maps to HTTP 409 Conflict.
 */
public class ReservationNotCancellableException extends ConflictException {

    public ReservationNotCancellableException(String reservationId, String currentStatus) {
        super(String.format(
            "Reservation '%s' cannot be cancelled in status '%s'",
            reservationId, currentStatus));
    }

    public ReservationNotCancellableException(String message) {
        super(message);
    }
}
