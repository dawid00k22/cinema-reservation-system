package com.cinema.schedule.application;

import com.cinema.schedule.application.port.in.AddMovieUseCase;
import com.cinema.schedule.application.port.in.EditMovieUseCase;
import com.cinema.schedule.application.port.out.MovieRepositoryPort;
import com.cinema.schedule.application.service.MovieApplicationService;
import com.cinema.schedule.domain.AgeCategory;
import com.cinema.schedule.domain.Genre;
import com.cinema.schedule.domain.Movie;
import com.cinema.schedule.domain.MovieId;
import com.cinema.shared.domain.ConflictException;
import com.cinema.shared.domain.NotFoundException;
import com.cinema.shared.domain.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for MovieApplicationService.
 *
 * <p>Requirements: 4.1–4.8
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("MovieApplicationService")
class MovieApplicationServiceTest {

    @Mock
    private MovieRepositoryPort movieRepository;

    private MovieApplicationService service;

    @BeforeEach
    void setUp() {
        service = new MovieApplicationService(movieRepository);
    }

    // =========================================================================
    // addMovie
    // =========================================================================

    @Test
    @DisplayName("addMovie with valid data → save called, returns MovieId")
    void addMovie_valid_saveCalledReturnsId() {
        AddMovieUseCase.AddMovieCommand command = new AddMovieUseCase.AddMovieCommand(
            "Inception", "A mind-bending thriller.", 148, Genre.THRILLER, AgeCategory.PG_13);

        MovieId result = service.add(command);

        assertThat(result).isNotNull();
        verify(movieRepository).save(any(Movie.class));
    }

    @Test
    @DisplayName("addMovie with empty title → throws ValidationException, save not called")
    void addMovie_emptyTitle_throwsValidationException() {
        AddMovieUseCase.AddMovieCommand command = new AddMovieUseCase.AddMovieCommand(
            "", "Description", 90, Genre.ACTION, AgeCategory.PG);

        assertThatThrownBy(() -> service.add(command))
            .isInstanceOf(ValidationException.class);

        verify(movieRepository, never()).save(any());
    }

    // =========================================================================
    // editMovie
    // =========================================================================

    @Test
    @DisplayName("editMovie with non-existent id → throws NotFoundException")
    void editMovie_notFound_throwsNotFoundException() {
        MovieId movieId = MovieId.generate();
        when(movieRepository.findById(movieId)).thenReturn(Optional.empty());

        EditMovieUseCase.EditMovieCommand command = new EditMovieUseCase.EditMovieCommand(
            movieId, "New Title", "New Desc", 100, Genre.DRAMA, AgeCategory.G);

        assertThatThrownBy(() -> service.edit(command))
            .isInstanceOf(NotFoundException.class);
    }

    // =========================================================================
    // removeMovie
    // =========================================================================

    @Test
    @DisplayName("removeMovie with future screenings → throws ConflictException, save not called")
    void removeMovie_hasFutureScreenings_throwsConflictException() {
        MovieId movieId = MovieId.generate();
        Movie movie = Movie.create(
            new com.cinema.schedule.domain.MovieTitle("Test"),
            new com.cinema.schedule.domain.MovieDescription("Desc"),
            new com.cinema.schedule.domain.Duration(90),
            Genre.ACTION,
            AgeCategory.G
        );
        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));
        when(movieRepository.hasFutureActiveScreenings(movieId)).thenReturn(true);

        assertThatThrownBy(() -> service.remove(movieId))
            .isInstanceOf(ConflictException.class);

        verify(movieRepository, never()).save(any());
    }

    @Test
    @DisplayName("removeMovie with no future screenings → deactivated and saved")
    void removeMovie_noFutureScreenings_deactivatedAndSaved() {
        MovieId movieId = MovieId.generate();
        Movie movie = Movie.create(
            new com.cinema.schedule.domain.MovieTitle("Test"),
            new com.cinema.schedule.domain.MovieDescription("Desc"),
            new com.cinema.schedule.domain.Duration(90),
            Genre.ACTION,
            AgeCategory.G
        );
        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));
        when(movieRepository.hasFutureActiveScreenings(movieId)).thenReturn(false);

        service.remove(movieId);

        assertThat(movie.isActive()).isFalse();
        verify(movieRepository).save(movie);
    }
}
