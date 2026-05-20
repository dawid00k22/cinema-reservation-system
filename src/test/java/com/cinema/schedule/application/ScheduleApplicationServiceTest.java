package com.cinema.schedule.application;

import com.cinema.schedule.application.port.in.GetScheduleUseCase;
import com.cinema.schedule.application.port.out.CinemaHallRepositoryPort;
import com.cinema.schedule.application.port.out.ClockPort;
import com.cinema.schedule.application.port.out.MovieRepositoryPort;
import com.cinema.schedule.application.port.out.ScreeningRepositoryPort;
import com.cinema.schedule.application.service.ScheduleApplicationService;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.quality.Strictness;
import org.mockito.junit.jupiter.MockitoSettings;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Unit tests for ScheduleApplicationService.
 *
 * <p>Requirements: 5.6, 7.1–7.6
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("ScheduleApplicationService")
class ScheduleApplicationServiceTest {

    @Mock private ScreeningRepositoryPort screeningRepository;
    @Mock private MovieRepositoryPort movieRepository;
    @Mock private CinemaHallRepositoryPort cinemaHallRepository;
    @Mock private ClockPort clock;

    private ScheduleApplicationService service;

    private static final Instant NOW = Instant.parse("2025-01-01T00:00:00Z");
    private static final Instant FUTURE = Instant.parse("2025-06-15T14:00:00Z");
    private static final Instant FUTURE_END = Instant.parse("2025-06-15T16:00:00Z");
    private static final Instant FUTURE2 = Instant.parse("2025-07-20T10:00:00Z");
    private static final Instant FUTURE2_END = Instant.parse("2025-07-20T12:00:00Z");

    @BeforeEach
    void setUp() {
        service = new ScheduleApplicationService(
            screeningRepository, movieRepository, cinemaHallRepository, clock);
        when(clock.now()).thenReturn(NOW);
    }

    private Movie buildMovie(MovieId id, String title, Genre genre) {
        return Movie.reconstitute(id,
            new MovieTitle(title),
            new MovieDescription("Description"),
            new Duration(120),
            genre,
            AgeCategory.PG_13,
            true);
    }

    private CinemaHall buildHall(CinemaHallId id, String name) {
        return CinemaHall.reconstitute(id, name, List.of());
    }

    private Screening buildScreening(MovieId movieId, CinemaHallId hallId, Instant start, Instant end) {
        return Screening.reconstitute(
            ScreeningId.generate(), movieId, hallId,
            new ScreeningTime(start, end),
            new BasePrice(new BigDecimal("25.00")),
            ScreeningStatus.SCHEDULED);
    }

    // =========================================================================
    // No filter
    // =========================================================================

    @Test
    @DisplayName("no filter → returns all active future screenings")
    void noFilter_returnsAllActiveScreenings() {
        MovieId movieId = MovieId.generate();
        CinemaHallId hallId = CinemaHallId.generate();
        Screening s1 = buildScreening(movieId, hallId, FUTURE, FUTURE_END);
        Screening s2 = buildScreening(movieId, hallId, FUTURE2, FUTURE2_END);

        when(screeningRepository.findActiveAfter(NOW)).thenReturn(List.of(s1, s2));
        when(movieRepository.findById(movieId)).thenReturn(Optional.of(buildMovie(movieId, "Inception", Genre.THRILLER)));
        when(cinemaHallRepository.findById(hallId)).thenReturn(Optional.of(buildHall(hallId, "Hall 1")));

        List<GetScheduleUseCase.ScreeningSummary> result = service.getSchedule(GetScheduleUseCase.ScheduleFilter.empty());

        assertThat(result).hasSize(2);
    }

    // =========================================================================
    // Date filter
    // =========================================================================

    @Test
    @DisplayName("date filter → only screenings on that date")
    void dateFilter_returnsOnlyMatchingDate() {
        MovieId movieId = MovieId.generate();
        CinemaHallId hallId = CinemaHallId.generate();
        Screening s1 = buildScreening(movieId, hallId, FUTURE, FUTURE_END);       // 2025-06-15
        Screening s2 = buildScreening(movieId, hallId, FUTURE2, FUTURE2_END);     // 2025-07-20

        when(screeningRepository.findActiveAfter(NOW)).thenReturn(List.of(s1, s2));
        when(movieRepository.findById(movieId)).thenReturn(Optional.of(buildMovie(movieId, "Inception", Genre.THRILLER)));
        when(cinemaHallRepository.findById(hallId)).thenReturn(Optional.of(buildHall(hallId, "Hall 1")));

        GetScheduleUseCase.ScheduleFilter filter = new GetScheduleUseCase.ScheduleFilter(
            Optional.of(LocalDate.of(2025, 6, 15)),
            Optional.empty(),
            Optional.empty()
        );

        List<GetScheduleUseCase.ScreeningSummary> result = service.getSchedule(filter);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).startTime()).isEqualTo(FUTURE);
    }

    // =========================================================================
    // Title filter
    // =========================================================================

    @Test
    @DisplayName("title filter (case-insensitive) → only matching movies")
    void titleFilter_caseInsensitive_returnsMatchingMovies() {
        MovieId movieId1 = MovieId.generate();
        MovieId movieId2 = MovieId.generate();
        CinemaHallId hallId = CinemaHallId.generate();
        Screening s1 = buildScreening(movieId1, hallId, FUTURE, FUTURE_END);
        Screening s2 = buildScreening(movieId2, hallId, FUTURE2, FUTURE2_END);

        when(screeningRepository.findActiveAfter(NOW)).thenReturn(List.of(s1, s2));
        when(movieRepository.findById(movieId1)).thenReturn(Optional.of(buildMovie(movieId1, "Inception", Genre.THRILLER)));
        when(movieRepository.findById(movieId2)).thenReturn(Optional.of(buildMovie(movieId2, "The Matrix", Genre.SCI_FI)));
        when(cinemaHallRepository.findById(hallId)).thenReturn(Optional.of(buildHall(hallId, "Hall 1")));

        GetScheduleUseCase.ScheduleFilter filter = new GetScheduleUseCase.ScheduleFilter(
            Optional.empty(),
            Optional.of("inception"),
            Optional.empty()
        );

        List<GetScheduleUseCase.ScreeningSummary> result = service.getSchedule(filter);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).movieTitle()).isEqualTo("Inception");
    }

    // =========================================================================
    // Genre filter
    // =========================================================================

    @Test
    @DisplayName("genre filter → only matching genre")
    void genreFilter_returnsOnlyMatchingGenre() {
        MovieId movieId1 = MovieId.generate();
        MovieId movieId2 = MovieId.generate();
        CinemaHallId hallId = CinemaHallId.generate();
        Screening s1 = buildScreening(movieId1, hallId, FUTURE, FUTURE_END);
        Screening s2 = buildScreening(movieId2, hallId, FUTURE2, FUTURE2_END);

        when(screeningRepository.findActiveAfter(NOW)).thenReturn(List.of(s1, s2));
        when(movieRepository.findById(movieId1)).thenReturn(Optional.of(buildMovie(movieId1, "Inception", Genre.THRILLER)));
        when(movieRepository.findById(movieId2)).thenReturn(Optional.of(buildMovie(movieId2, "The Matrix", Genre.SCI_FI)));
        when(cinemaHallRepository.findById(hallId)).thenReturn(Optional.of(buildHall(hallId, "Hall 1")));

        GetScheduleUseCase.ScheduleFilter filter = new GetScheduleUseCase.ScheduleFilter(
            Optional.empty(),
            Optional.empty(),
            Optional.of(Genre.SCI_FI)
        );

        List<GetScheduleUseCase.ScreeningSummary> result = service.getSchedule(filter);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).movieTitle()).isEqualTo("The Matrix");
    }

    // =========================================================================
    // Combined AND filter
    // =========================================================================

    @Test
    @DisplayName("combined AND filter → intersection only")
    void combinedFilter_returnsIntersection() {
        MovieId movieId1 = MovieId.generate();
        MovieId movieId2 = MovieId.generate();
        CinemaHallId hallId = CinemaHallId.generate();
        Screening s1 = buildScreening(movieId1, hallId, FUTURE, FUTURE_END);       // 2025-06-15, THRILLER
        Screening s2 = buildScreening(movieId2, hallId, FUTURE2, FUTURE2_END);     // 2025-07-20, SCI_FI

        when(screeningRepository.findActiveAfter(NOW)).thenReturn(List.of(s1, s2));
        when(movieRepository.findById(movieId1)).thenReturn(Optional.of(buildMovie(movieId1, "Inception", Genre.THRILLER)));
        when(movieRepository.findById(movieId2)).thenReturn(Optional.of(buildMovie(movieId2, "The Matrix", Genre.SCI_FI)));
        when(cinemaHallRepository.findById(hallId)).thenReturn(Optional.of(buildHall(hallId, "Hall 1")));

        // Filter: date=2025-06-15 AND genre=THRILLER → only s1
        GetScheduleUseCase.ScheduleFilter filter = new GetScheduleUseCase.ScheduleFilter(
            Optional.of(LocalDate.of(2025, 6, 15)),
            Optional.empty(),
            Optional.of(Genre.THRILLER)
        );

        List<GetScheduleUseCase.ScreeningSummary> result = service.getSchedule(filter);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).movieTitle()).isEqualTo("Inception");
    }

    // =========================================================================
    // Empty result
    // =========================================================================

    @Test
    @DisplayName("empty result → empty list, no error")
    void emptyResult_returnsEmptyList() {
        when(screeningRepository.findActiveAfter(NOW)).thenReturn(List.of());

        List<GetScheduleUseCase.ScreeningSummary> result = service.getSchedule(GetScheduleUseCase.ScheduleFilter.empty());

        assertThat(result).isEmpty();
    }
}
