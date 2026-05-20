package com.cinema.schedule.application.service;

import com.cinema.schedule.application.port.in.GetScheduleUseCase;
import com.cinema.schedule.application.port.out.CinemaHallRepositoryPort;
import com.cinema.schedule.application.port.out.ClockPort;
import com.cinema.schedule.application.port.out.MovieRepositoryPort;
import com.cinema.schedule.application.port.out.ScreeningRepositoryPort;
import com.cinema.schedule.domain.CinemaHall;
import com.cinema.schedule.domain.Movie;
import com.cinema.schedule.domain.Screening;

import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

/**
 * Application service implementing schedule browsing use cases.
 *
 * <p>Requirements: 5.6, 7.1–7.6
 */
public class ScheduleApplicationService implements GetScheduleUseCase {

    private final ScreeningRepositoryPort screeningRepository;
    private final MovieRepositoryPort movieRepository;
    private final CinemaHallRepositoryPort cinemaHallRepository;
    private final ClockPort clock;

    public ScheduleApplicationService(ScreeningRepositoryPort screeningRepository,
                                      MovieRepositoryPort movieRepository,
                                      CinemaHallRepositoryPort cinemaHallRepository,
                                      ClockPort clock) {
        this.screeningRepository = screeningRepository;
        this.movieRepository = movieRepository;
        this.cinemaHallRepository = cinemaHallRepository;
        this.clock = clock;
    }

    @Override
    public List<ScreeningSummary> getSchedule(ScheduleFilter filter) {
        List<Screening> screenings = screeningRepository.findActiveAfter(clock.now());

        return screenings.stream()
            .filter(s -> matchesDateFilter(s, filter))
            .filter(s -> matchesTitleFilter(s, filter))
            .filter(s -> matchesGenreFilter(s, filter))
            .map(s -> toSummary(s))
            .toList();
    }

    private boolean matchesDateFilter(Screening screening, ScheduleFilter filter) {
        return filter.date().map(date -> {
            var screeningDate = screening.getScreeningTime().startTime()
                .atZone(ZoneOffset.UTC).toLocalDate();
            return screeningDate.equals(date);
        }).orElse(true);
    }

    private boolean matchesTitleFilter(Screening screening, ScheduleFilter filter) {
        return filter.titleContains().map(title -> {
            Optional<Movie> movie = movieRepository.findById(screening.getMovieId());
            return movie.map(m -> m.getTitle().value()
                .toLowerCase().contains(title.toLowerCase()))
                .orElse(false);
        }).orElse(true);
    }

    private boolean matchesGenreFilter(Screening screening, ScheduleFilter filter) {
        return filter.genre().map(genre -> {
            Optional<Movie> movie = movieRepository.findById(screening.getMovieId());
            return movie.map(m -> m.getGenre() == genre).orElse(false);
        }).orElse(true);
    }

    private ScreeningSummary toSummary(Screening screening) {
        Movie movie = movieRepository.findById(screening.getMovieId()).orElseThrow();
        CinemaHall hall = cinemaHallRepository.findById(screening.getCinemaHallId()).orElseThrow();

        return new ScreeningSummary(
            screening.getId(),
            movie.getTitle().value(),
            screening.getScreeningTime().startTime(),
            hall.getName(),
            screening.getBasePrice().amount()
        );
    }
}
