package com.cinema.booking.domain;

import com.cinema.shared.domain.DomainException;

/**
 * Thrown when a reservation cannot be cancelled due to its current status.
 * Maps to HTTP 409 Conflict.
 */
public class ReservationNotCancellableException extends DomainException {

    public ReservationNotCancellableException(String message) {
        super(message);
    }

    public static ReservationNotCancellableException forStatus(ReservationStatus status) {
        return new ReservationNotCancellableException(
            "Reservation cannot be cancelled in status: " + status);
    }
}
