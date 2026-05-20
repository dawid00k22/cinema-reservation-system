package com.cinema.schedule.infrastructure.web;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for a screening summary in the schedule list.
 */
public record ScreeningSummaryResponse(
    UUID screeningId,
    String movieTitle,
    Instant startTime,
    String hallName,
    BigDecimal basePrice
) {}
