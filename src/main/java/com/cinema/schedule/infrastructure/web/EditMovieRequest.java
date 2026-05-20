package com.cinema.schedule.infrastructure.web;

import com.cinema.schedule.domain.AgeCategory;
import com.cinema.schedule.domain.Genre;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for editing an existing movie.
 */
public record EditMovieRequest(
    @NotBlank @Size(max = 255) String title,
    @NotBlank @Size(max = 2000) String description,
    @Min(1) @Max(600) int durationMin,
    @NotNull Genre genre,
    @NotNull AgeCategory ageCategory
) {}
