package com.cinema.booking.domain;

import com.cinema.identity.domain.UserId;
import com.cinema.schedule.domain.ScreeningId;

import java.time.Instant;

/**
 * Domain event emitted when a reservation is confirmed after payment.
 *
 * <p>Requirements: 12.1, 15.1
 */
public record ReservationConfirmed(
    ReservationId reservationId,
    UserId userId,
    ScreeningId screeningId,
    Instant confirmedAt
) {}
