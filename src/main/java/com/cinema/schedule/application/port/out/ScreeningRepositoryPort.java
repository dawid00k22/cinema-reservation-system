package com.cinema.schedule.application.port.out;

import com.cinema.schedule.domain.CinemaHallId;
import com.cinema.schedule.domain.MovieId;
import com.cinema.schedule.domain.Screening;
import com.cinema.schedule.domain.ScreeningId;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Output port for Screening persistence operations.
 */
public interface ScreeningRepositoryPort {

    void save(Screening screening);

    Optional<Screening> findById(ScreeningId id);

    List<Screening> findByHallAndTimeRange(CinemaHallId hallId, Instant from, Instant to);

    List<Screening> findActiveAfter(Instant now);

    List<Screening> findByMovieId(MovieId movieId);
}
