package com.cinema.schedule.application.port.in;

import com.cinema.schedule.domain.MovieId;

/**
 * Input port for removing (deactivating) a movie from the catalog.
 *
 * <p>Requirements: 4.6–4.8
 */
public interface RemoveMovieUseCase {

    void remove(MovieId movieId);
}
