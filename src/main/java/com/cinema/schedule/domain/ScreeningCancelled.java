package com.cinema.schedule.domain;

import java.time.Instant;

/**
 * Domain event emitted when a screening is cancelled.
 *
 * <p>Requirements: 15.3
 */
public record ScreeningCancelled(
    ScreeningId screeningId,
    Instant cancelledAt
) {}
