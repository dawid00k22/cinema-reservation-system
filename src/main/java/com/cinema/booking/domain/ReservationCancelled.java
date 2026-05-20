package com.cinema.booking.domain;

import com.cinema.identity.domain.UserId;
import com.cinema.schedule.domain.ScreeningId;

import java.time.Instant;

/**
 * Domain event emitted when a reservation is cancelled.
 *
 * <p>Requirements: 10.5, 15.1
 */
public record ReservationCancelled(
    ReservationId reservationId,
    UserId userId,
    ScreeningId screeningId,
    Instant cancelledAt
) {}
