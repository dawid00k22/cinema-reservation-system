package com.cinema.booking.domain;

import com.cinema.identity.domain.UserId;

import java.time.Instant;

/**
 * Domain event emitted when a ticket is available for the customer.
 *
 * <p>Requirements: 12.9, 15.1
 */
public record TicketAvailable(
    TicketId ticketId,
    ReservationId reservationId,
    UserId userId,
    Instant availableAt
) {}
