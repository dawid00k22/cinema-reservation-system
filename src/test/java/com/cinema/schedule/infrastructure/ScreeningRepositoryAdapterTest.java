package com.cinema.schedule.infrastructure;

import com.cinema.schedule.domain.AgeCategory;
import com.cinema.schedule.domain.BasePrice;
import com.cinema.schedule.domain.CinemaHall;
import com.cinema.schedule.domain.CinemaHallId;
import com.cinema.schedule.domain.Duration;
import com.cinema.schedule.domain.Genre;
import com.cinema.schedule.domain.Movie;
import com.cinema.schedule.domain.MovieDescription;
import com.cinema.schedule.domain.MovieId;
import com.cinema.schedule.domain.MovieTitle;
import com.cinema.schedule.domain.Screening;
import com.cinema.schedule.domain.ScreeningId;
import com.cinema.schedule.domain.ScreeningStatus;
import com.cinema.schedule.domain.ScreeningTime;
import com.cinema.schedule.infrastructure.persistence.CinemaHallJpaEntity;
import com.cinema.schedule.infrastructure.persistence.CinemaHallJpaRepository;
import com.cinema.schedule.infrastructure.persistence.MovieJpaEntity;
import com.cinema.schedule.infrastructure.persistence.MovieJpaRepository;
import com.cinema.schedule.infrastructure.persistence.ScreeningRepositoryAdapter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for {@link ScreeningRepositoryAdapter} using H2 in-memory database.
 *
 * <p>Requirements: 5.1–5.8
 */
@DataJpaTest
@ActiveProfiles("test")
@Import(ScreeningRepositoryAdapter.class)
@DisplayName("ScreeningRepositoryAdapter")
class ScreeningRepositoryAdapterTest {

    @Autowired
    private ScreeningRepositoryAdapter repository;

    @Autowired
    private MovieJpaRepository movieJpaRepository;

    @Autowired
    private CinemaHallJpaRepository cinemaHallJpaRepository;

    private MovieId movieId;
    private CinemaHallId hallId;

    @BeforeEach
    void setUp() {
        // Persist required movie and hall for FK constraints
        Movie movie = Movie.create(
            new MovieTitle("Test Movie"),
            new MovieDescription("Description"),
            new Duration(120),
            Genre.ACTION,
            AgeCategory.PG_13
        );
        movieJpaRepository.save(MovieJpaEntity.toEntity(movie));
        movieId = movie.getId();

        CinemaHall hall = CinemaHall.create("Hall 1", List.of());
        cinemaHallJpaRepository.save(CinemaHallJpaEntity.toEntity(hall));
        hallId = hall.getId();
    }

    private Screening buildScreening(Instant start, Instant end) {
        return Screening.reconstitute(
            ScreeningId.generate(),
            movieId,
            hallId,
            new ScreeningTime(start, end),
            new BasePrice(new BigDecimal("25.00")),
            ScreeningStatus.SCHEDULED
        );
    }

    // =========================================================================
    // save + findById
    // =========================================================================

    @Test
    @DisplayName("save() then findById() returns the same screening")
    void saveAndFindById_returnsSameScreening() {
        Instant start = Instant.parse("2025-06-01T10:00:00Z");
        Instant end = Instant.parse("2025-06-01T12:00:00Z");
        Screening screening = buildScreening(start, end);

        repository.save(screening);
        Optional<Screening> found = repository.findById(screening.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(screening.getId());
        assertThat(found.get().getStatus()).isEqualTo(ScreeningStatus.SCHEDULED);
        assertThat(found.get().getScreeningTime().startTime()).isEqualTo(start);
    }

    // =========================================================================
    // findByHallAndTimeRange
    // =========================================================================

    @Test
    @DisplayName("findByHallAndTimeRange returns screenings in range")
    void findByHallAndTimeRange_returnsScreeningsInRange() {
        Instant start1 = Instant.parse("2025-06-01T10:00:00Z");
        Instant end1 = Instant.parse("2025-06-01T12:00:00Z");
        Instant start2 = Instant.parse("2025-06-01T14:00:00Z");
        Instant end2 = Instant.parse("2025-06-01T16:00:00Z");
        Instant start3 = Instant.parse("2025-06-02T10:00:00Z");
        Instant end3 = Instant.parse("2025-06-02T12:00:00Z");

        repository.save(buildScreening(start1, end1));
        repository.save(buildScreening(start2, end2));
        repository.save(buildScreening(start3, end3));

        // Query for 2025-06-01 only
        List<Screening> result = repository.findByHallAndTimeRange(
            hallId,
            Instant.parse("2025-06-01T00:00:00Z"),
            Instant.parse("2025-06-01T23:59:59Z")
        );

        assertThat(result).hasSize(2);
    }

    // =========================================================================
    // findActiveAfter
    // =========================================================================

    @Test
    @DisplayName("findActiveAfter returns only future SCHEDULED screenings")
    void findActiveAfter_returnsOnlyFutureScheduled() {
        Instant past = Instant.parse("2020-01-01T10:00:00Z");
        Instant pastEnd = Instant.parse("2020-01-01T12:00:00Z");
        Instant future = Instant.parse("2030-01-01T10:00:00Z");
        Instant futureEnd = Instant.parse("2030-01-01T12:00:00Z");

        Screening pastScreening = buildScreening(past, pastEnd);
        Screening futureScreening = buildScreening(future, futureEnd);

        repository.save(pastScreening);
        repository.save(futureScreening);

        List<Screening> result = repository.findActiveAfter(Instant.now());

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(futureScreening.getId());
    }

    // =========================================================================
    // findById — unknown
    // =========================================================================

    @Test
    @DisplayName("findById() returns empty Optional for unknown ScreeningId")
    void findById_unknownId_returnsEmpty() {
        Optional<Screening> found = repository.findById(ScreeningId.generate());

        assertThat(found).isEmpty();
    }
}
