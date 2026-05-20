package com.cinema.schedule.infrastructure.web;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Request DTO for setting a screening's base price.
 */
public record SetPriceRequest(
    @NotNull @DecimalMin("0.01") BigDecimal basePrice
) {}
