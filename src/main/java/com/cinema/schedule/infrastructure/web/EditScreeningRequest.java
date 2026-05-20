package com.cinema.schedule.infrastructure.web;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Request DTO for editing an existing screening.
 */
public record EditScreeningRequest(
    @NotNull Instant startTime,
    @NotNull Instant endTime,
    @NotNull UUID cinemaHallId,
    @NotNull @DecimalMin("0.01") BigDecimal basePrice
) {}
