package com.cinema.schedule.application.service;

import com.cinema.schedule.application.port.in.AddMovieUseCase;
import com.cinema.schedule.application.port.in.EditMovieUseCase;
import com.cinema.schedule.application.port.in.RemoveMovieUseCase;
import com.cinema.schedule.application.port.out.MovieRepositoryPort;
import com.cinema.schedule.domain.AgeCategory;
import com.cinema.schedule.domain.Duration;
import com.cinema.schedule.domain.Genre;
import com.cinema.schedule.domain.Movie;
import com.cinema.schedule.domain.MovieDescription;
import com.cinema.schedule.domain.MovieId;
import com.cinema.schedule.domain.MovieTitle;
import com.cinema.shared.domain.ConflictException;
import com.cinema.shared.domain.NotFoundException;

/**
 * Application service implementing movie catalog management use cases.
 *
 * <p>Requirements: 4.1–4.8
 */
public class MovieApplicationService implements AddMovieUseCase, EditMovieUseCase, RemoveMovieUseCase {

    private final MovieRepositoryPort movieRepository;

    public MovieApplicationService(MovieRepositoryPort movieRepository) {
        this.movieRepository = movieRepository;
    }

    @Override
    public MovieId add(AddMovieCommand command) {
        Movie movie = Movie.create(
            new MovieTitle(command.title()),
            new MovieDescription(command.description()),
            new Duration(command.durationMin()),
            command.genre(),
            command.ageCategory()
        );
        movieRepository.save(movie);
        return movie.getId();
    }

    @Override
    public void edit(EditMovieCommand command) {
        Movie movie = movieRepository.findById(command.movieId())
            .orElseThrow(() -> NotFoundException.of("Movie", command.movieId().value()));

        movie.update(
            new MovieTitle(command.title()),
            new MovieDescription(command.description()),
            new Duration(command.durationMin()),
            command.genre(),
            command.ageCategory()
        );
        movieRepository.save(movie);
    }

    @Override
    public void remove(MovieId movieId) {
        Movie movie = movieRepository.findById(movieId)
            .orElseThrow(() -> NotFoundException.of("Movie", movieId.value()));

        if (movieRepository.hasFutureActiveScreenings(movieId)) {
            throw new ConflictException("Cannot remove movie with future active screenings");
        }

        movie.deactivate();
        movieRepository.save(movie);
    }
}
