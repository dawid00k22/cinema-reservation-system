package com.cinema.schedule.domain;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Domain event emitted when a new screening is created.
 *
 * <p>Requirements: 15.3
 */
public record ScreeningCreated(
    ScreeningId screeningId,
    MovieId movieId,
    CinemaHallId cinemaHallId,
    Instant startTime,
    BigDecimal basePrice
) {}
