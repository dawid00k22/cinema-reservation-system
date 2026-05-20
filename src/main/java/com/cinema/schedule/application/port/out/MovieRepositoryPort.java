package com.cinema.schedule.application.port.out;

import com.cinema.schedule.domain.Genre;
import com.cinema.schedule.domain.Movie;
import com.cinema.schedule.domain.MovieId;

import java.util.List;
import java.util.Optional;

/**
 * Output port for Movie persistence operations.
 */
public interface MovieRepositoryPort {

    void save(Movie movie);

    Optional<Movie> findById(MovieId id);

    List<Movie> findAll();

    List<Movie> findByTitleContaining(String title);

    List<Movie> findByGenre(Genre genre);

    boolean hasFutureActiveScreenings(MovieId movieId);
}
