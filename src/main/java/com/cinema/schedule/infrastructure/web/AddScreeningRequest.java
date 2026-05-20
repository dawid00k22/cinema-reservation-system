package com.cinema.schedule.infrastructure.web;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Request DTO for adding a new screening.
 */
public record AddScreeningRequest(
    @NotNull UUID movieId,
    @NotNull UUID cinemaHallId,
    @NotNull Instant startTime,
    @NotNull Instant endTime,
    @NotNull @DecimalMin("0.01") BigDecimal basePrice
) {}
