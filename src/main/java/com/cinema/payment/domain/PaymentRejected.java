package com.cinema.payment.domain;

import com.cinema.booking.domain.ReservationId;
import com.cinema.identity.domain.UserId;

import java.time.Instant;

/**
 * Domain event emitted when a Payment transitions to REJECTED.
 *
 * <p>Requirements: 11.4, 11.11, 15.2
 */
public record PaymentRejected(
    PaymentId paymentId,
    ReservationId reservationId,
    UserId userId,
    Instant rejectedAt
) {}
