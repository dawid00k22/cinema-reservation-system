package com.cinema.schedule.infrastructure;

import com.cinema.schedule.domain.AgeCategory;
import com.cinema.schedule.domain.Duration;
import com.cinema.schedule.domain.Genre;
import com.cinema.schedule.domain.Movie;
import com.cinema.schedule.domain.MovieDescription;
import com.cinema.schedule.domain.MovieId;
import com.cinema.schedule.domain.MovieTitle;
import com.cinema.schedule.infrastructure.persistence.MovieRepositoryAdapter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for {@link MovieRepositoryAdapter} using H2 in-memory database.
 *
 * <p>Requirements: 4.1–4.8
 */
@DataJpaTest
@ActiveProfiles("test")
@Import(MovieRepositoryAdapter.class)
@DisplayName("MovieRepositoryAdapter")
class MovieRepositoryAdapterTest {

    @Autowired
    private MovieRepositoryAdapter repository;

    private Movie buildMovie(String title, Genre genre) {
        return Movie.create(
            new MovieTitle(title),
            new MovieDescription("A great movie about " + title),
            new Duration(120),
            genre,
            AgeCategory.PG_13
        );
    }

    // =========================================================================
    // save + findById
    // =========================================================================

    @Test
    @DisplayName("save() then findById() returns the same movie")
    void saveAndFindById_returnsSameMovie() {
        Movie movie = buildMovie("Inception", Genre.THRILLER);

        repository.save(movie);
        Optional<Movie> found = repository.findById(movie.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(movie.getId());
        assertThat(found.get().getTitle().value()).isEqualTo("Inception");
        assertThat(found.get().getGenre()).isEqualTo(Genre.THRILLER);
        assertThat(found.get().isActive()).isTrue();
    }

    // =========================================================================
    // findByTitleContaining case-insensitive
    // =========================================================================

    @Test
    @DisplayName("findByTitleContaining is case-insensitive")
    void findByTitleContaining_caseInsensitive() {
        repository.save(buildMovie("Inception", Genre.THRILLER));
        repository.save(buildMovie("The Matrix", Genre.SCI_FI));

        List<Movie> result = repository.findByTitleContaining("inception");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle().value()).isEqualTo("Inception");
    }

    // =========================================================================
    // hasFutureActiveScreenings
    // =========================================================================

    @Test
    @DisplayName("hasFutureActiveScreenings returns false when no screenings exist")
    void hasFutureActiveScreenings_noScreenings_returnsFalse() {
        Movie movie = buildMovie("Test Movie", Genre.ACTION);
        repository.save(movie);

        boolean result = repository.hasFutureActiveScreenings(movie.getId());

        assertThat(result).isFalse();
    }

    // =========================================================================
    // findById — unknown
    // =========================================================================

    @Test
    @DisplayName("findById() returns empty Optional for unknown MovieId")
    void findById_unknownId_returnsEmpty() {
        Optional<Movie> found = repository.findById(MovieId.generate());

        assertThat(found).isEmpty();
    }
}
