package com.cinema.payment.domain;

import com.cinema.booking.domain.ReservationId;
import com.cinema.identity.domain.UserId;
import com.cinema.shared.domain.Money;

import java.time.Instant;

/**
 * Domain event emitted when a Payment transitions to ACCEPTED.
 *
 * <p>Requirements: 11.2, 11.10, 15.2
 */
public record PaymentAccepted(
    PaymentId paymentId,
    ReservationId reservationId,
    UserId userId,
    Money amount,
    Instant acceptedAt
) {}
