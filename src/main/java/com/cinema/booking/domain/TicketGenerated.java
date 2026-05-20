package com.cinema.booking.domain;

import com.cinema.identity.domain.UserId;

import java.time.Instant;

/**
 * Domain event emitted when a ticket is generated and persisted.
 *
 * <p>Requirements: 12.3, 15.1
 */
public record TicketGenerated(
    TicketId ticketId,
    ReservationId reservationId,
    UserId userId,
    Instant generatedAt
) {}
