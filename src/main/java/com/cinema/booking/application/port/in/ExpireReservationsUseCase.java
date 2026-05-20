package com.cinema.booking.application.port.in;

/**
 * Input port for expiring overdue pending reservations.
 *
 * <p>Requirements: 9.1–9.4
 */
public interface ExpireReservationsUseCase {

    void expireOverdue();
}
