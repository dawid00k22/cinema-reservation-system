package com.cinema.payment.domain;

import com.cinema.booking.domain.ReservationId;
import com.cinema.identity.domain.UserId;
import com.cinema.shared.domain.Money;

import java.time.Instant;

/**
 * Domain event emitted when a new Payment is created.
 *
 * <p>Requirements: 11.1, 15.2
 */
public record PaymentCreated(
    PaymentId paymentId,
    ReservationId reservationId,
    UserId userId,
    Money amount,
    Instant createdAt
) {}
