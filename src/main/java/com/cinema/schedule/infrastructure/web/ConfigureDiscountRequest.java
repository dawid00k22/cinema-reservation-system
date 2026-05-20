package com.cinema.schedule.infrastructure.web;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Request DTO for configuring a discount rule.
 */
public record ConfigureDiscountRequest(
    @NotNull @DecimalMin("0.0") @DecimalMax("1.0") BigDecimal fraction
) {}
