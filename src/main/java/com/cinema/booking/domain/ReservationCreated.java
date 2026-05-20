package com.cinema.booking.domain;

import com.cinema.identity.domain.UserId;
import com.cinema.schedule.domain.ScreeningId;

import java.time.Instant;

/**
 * Domain event emitted when a reservation is successfully created.
 *
 * <p>Requirements: 8.6, 15.1
 */
public record ReservationCreated(
    ReservationId reservationId,
    UserId userId,
    ScreeningId screeningId,
    Instant createdAt
) {}
