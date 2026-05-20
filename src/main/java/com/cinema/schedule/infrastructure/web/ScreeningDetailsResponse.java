package com.cinema.schedule.infrastructure.web;

import com.cinema.schedule.domain.AgeCategory;
import com.cinema.schedule.domain.DiscountRule;
import com.cinema.schedule.domain.Genre;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for full screening details.
 */
public record ScreeningDetailsResponse(
    UUID screeningId,
    MovieInfo movie,
    HallInfo hall,
    Instant startTime,
    Instant endTime,
    BigDecimal basePrice,
    List<DiscountRuleInfo> discountRules
) {
    public record MovieInfo(
        UUID id,
        String title,
        String description,
        int durationMin,
        Genre genre,
        AgeCategory ageCategory
    ) {}

    public record HallInfo(
        UUID id,
        String name,
        int seatCount
    ) {}

    public record DiscountRuleInfo(
        String ticketType,
        BigDecimal fraction
    ) {}
}
