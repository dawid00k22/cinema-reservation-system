package com.cinema.booking.domain;

import com.cinema.identity.domain.UserId;
import com.cinema.schedule.domain.ScreeningId;

import java.time.Instant;

/**
 * Domain event emitted when a reservation expires.
 *
 * <p>Requirements: 9.3, 15.1
 */
public record ReservationExpired(
    ReservationId reservationId,
    UserId userId,
    ScreeningId screeningId,
    Instant expiredAt
) {}
