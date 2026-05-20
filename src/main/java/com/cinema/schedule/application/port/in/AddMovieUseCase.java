package com.cinema.schedule.application.port.in;

import com.cinema.schedule.domain.AgeCategory;
import com.cinema.schedule.domain.Genre;
import com.cinema.schedule.domain.MovieId;

/**
 * Input port for adding a new movie to the catalog.
 *
 * <p>Requirements: 4.1, 4.2
 */
public interface AddMovieUseCase {

    MovieId add(AddMovieCommand command);

    record AddMovieCommand(
        String title,
        String description,
        int durationMin,
        Genre genre,
        AgeCategory ageCategory
    ) {}
}
