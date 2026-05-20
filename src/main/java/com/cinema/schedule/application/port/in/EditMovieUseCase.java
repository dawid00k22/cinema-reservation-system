package com.cinema.schedule.application.port.in;

import com.cinema.schedule.domain.AgeCategory;
import com.cinema.schedule.domain.Genre;
import com.cinema.schedule.domain.MovieId;

/**
 * Input port for editing an existing movie.
 *
 * <p>Requirements: 4.3–4.5
 */
public interface EditMovieUseCase {

    void edit(EditMovieCommand command);

    record EditMovieCommand(
        MovieId movieId,
        String title,
        String description,
        int durationMin,
        Genre genre,
        AgeCategory ageCategory
    ) {}
}
