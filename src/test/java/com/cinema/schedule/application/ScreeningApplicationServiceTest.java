package com.cinema.schedule.application;

import com.cinema.schedule.application.port.in.AddScreeningUseCase;
import com.cinema.schedule.application.port.in.RemoveScreeningUseCase;
import com.cinema.schedule.application.port.out.BookingAvailabilityCheckPort;
import com.cinema.schedule.application.port.out.CinemaHallRepositoryPort;
import com.cinema.schedule.application.port.out.DiscountRuleRepositoryPort;
import com.cinema.schedule.application.port.out.MovieRepositoryPort;
import com.cinema.schedule.application.port.out.ScreeningRepositoryPort;
import com.cinema.schedule.application.service.ScreeningApplicationService;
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
import com.cinema.schedule.domain.ScreeningCancelled;
import com.cinema.schedule.domain.ScreeningCreated;
import com.cinema.schedule.domain.ScreeningId;
import com.cinema.schedule.domain.ScreeningStatus;
import com.cinema.schedule.domain.ScreeningTime;
import com.cinema.shared.domain.ConflictException;
import com.cinema.shared.domain.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for ScreeningApplicationService.
 *
 * <p>Requirements: 5.1–5.8
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ScreeningApplicationService")
class ScreeningApplicationServiceTest {

    @Mock private ScreeningRepositoryPort screeningRepository;
    @Mock private MovieRepositoryPort movieRepository;
    @Mock private CinemaHallRepositoryPort cinemaHallRepository;
    @Mock private DiscountRuleRepositoryPort discountRuleRepository;
    @Mock private BookingAvailabilityCheckPort bookingAvailabilityCheck;
    @Mock private ApplicationEventPublisher eventPublisher;

    private ScreeningApplicationService service;

    private static final Instant START = Instant.parse("2025-06-01T10:00:00Z");
    private static final Instant END = Instant.parse("2025-06-01T12:00:00Z");

    @BeforeEach
    void setUp() {
        service = new ScreeningApplicationService(
            screeningRepository, movieRepository, cinemaHallRepository,
            discountRuleRepository, bookingAvailabilityCheck, eventPublisher);
    }

    private Movie buildMovie(MovieId id) {
        return Movie.reconstitute(id,
            new MovieTitle("Test Movie"),
            new MovieDescription("Description"),
            new Duration(120),
            Genre.ACTION,
            AgeCategory.PG_13,
            true);
    }

    private CinemaHall buildHall(CinemaHallId id) {
        return CinemaHall.reconstitute(id, "Hall 1", List.of());
    }

    // =========================================================================
    // addScreening
    // =========================================================================

    @Test
    @DisplayName("addScreening valid → save called, ScreeningCreated published")
    void addScreening_valid_saveCalledEventPublished() {
        MovieId movieId = MovieId.generate();
        CinemaHallId hallId = CinemaHallId.generate();

        when(movieRepository.findById(movieId)).thenReturn(Optional.of(buildMovie(movieId)));
        when(cinemaHallRepository.findById(hallId)).thenReturn(Optional.of(buildHall(hallId)));
        when(screeningRepository.findByHallAndTimeRange(any(), any(), any())).thenReturn(List.of());

        AddScreeningUseCase.AddScreeningCommand command = new AddScreeningUseCase.AddScreeningCommand(
            movieId, hallId, START, END, new BigDecimal("25.00"));

        ScreeningId result = service.add(command);

        assertThat(result).isNotNull();
        verify(screeningRepository).save(any(Screening.class));
        ArgumentCaptor<ScreeningCreated> eventCaptor = ArgumentCaptor.forClass(ScreeningCreated.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());
        assertThat(eventCaptor.getValue().screeningId()).isEqualTo(result);
    }

    @Test
    @DisplayName("addScreening with collision → throws ConflictException, save not called")
    void addScreening_collision_throwsConflictException() {
        MovieId movieId = MovieId.generate();
        CinemaHallId hallId = CinemaHallId.generate();

        when(movieRepository.findById(movieId)).thenReturn(Optional.of(buildMovie(movieId)));
        when(cinemaHallRepository.findById(hallId)).thenReturn(Optional.of(buildHall(hallId)));

        // Existing screening overlaps
        Screening existing = Screening.reconstitute(
            ScreeningId.generate(), movieId, hallId,
            new ScreeningTime(START, END),
            new BasePrice(new BigDecimal("20.00")),
            ScreeningStatus.SCHEDULED);
        when(screeningRepository.findByHallAndTimeRange(any(), any(), any()))
            .thenReturn(List.of(existing));

        AddScreeningUseCase.AddScreeningCommand command = new AddScreeningUseCase.AddScreeningCommand(
            movieId, hallId, START, END, new BigDecimal("25.00"));

        assertThatThrownBy(() -> service.add(command))
            .isInstanceOf(ConflictException.class);

        verify(screeningRepository, never()).save(any());
    }

    @Test
    @DisplayName("addScreening with movie not found → throws NotFoundException")
    void addScreening_movieNotFound_throwsNotFoundException() {
        MovieId movieId = MovieId.generate();
        CinemaHallId hallId = CinemaHallId.generate();

        when(movieRepository.findById(movieId)).thenReturn(Optional.empty());

        AddScreeningUseCase.AddScreeningCommand command = new AddScreeningUseCase.AddScreeningCommand(
            movieId, hallId, START, END, new BigDecimal("25.00"));

        assertThatThrownBy(() -> service.add(command))
            .isInstanceOf(NotFoundException.class);
    }

    // =========================================================================
    // removeScreening
    // =========================================================================

    @Test
    @DisplayName("removeScreening with active reservations → throws ConflictException")
    void removeScreening_hasReservations_throwsConflictException() {
        ScreeningId screeningId = ScreeningId.generate();
        MovieId movieId = MovieId.generate();
        CinemaHallId hallId = CinemaHallId.generate();

        Screening screening = Screening.reconstitute(
            screeningId, movieId, hallId,
            new ScreeningTime(START, END),
            new BasePrice(new BigDecimal("20.00")),
            ScreeningStatus.SCHEDULED);

        when(screeningRepository.findById(screeningId)).thenReturn(Optional.of(screening));
        when(bookingAvailabilityCheck.hasActiveReservationsOrTickets(screeningId)).thenReturn(true);

        assertThatThrownBy(() -> service.remove(screeningId))
            .isInstanceOf(ConflictException.class);
    }

    @Test
    @DisplayName("removeScreening no reservations → cancelled and saved, ScreeningCancelled published")
    void removeScreening_noReservations_cancelledAndSaved() {
        ScreeningId screeningId = ScreeningId.generate();
        MovieId movieId = MovieId.generate();
        CinemaHallId hallId = CinemaHallId.generate();

        Screening screening = Screening.reconstitute(
            screeningId, movieId, hallId,
            new ScreeningTime(START, END),
            new BasePrice(new BigDecimal("20.00")),
            ScreeningStatus.SCHEDULED);

        when(screeningRepository.findById(screeningId)).thenReturn(Optional.of(screening));
        when(bookingAvailabilityCheck.hasActiveReservationsOrTickets(screeningId)).thenReturn(false);

        service.remove(screeningId);

        assertThat(screening.getStatus()).isEqualTo(ScreeningStatus.CANCELLED);
        verify(screeningRepository).save(screening);
        ArgumentCaptor<ScreeningCancelled> eventCaptor = ArgumentCaptor.forClass(ScreeningCancelled.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());
        assertThat(eventCaptor.getValue().screeningId()).isEqualTo(screeningId);
    }

    // =========================================================================
    // getScreeningDetails
    // =========================================================================

    @Test
    @DisplayName("getScreeningDetails not found → throws NotFoundException")
    void getScreeningDetails_notFound_throwsNotFoundException() {
        ScreeningId screeningId = ScreeningId.generate();
        when(screeningRepository.findById(screeningId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getDetails(screeningId))
            .isInstanceOf(NotFoundException.class);
    }
}
