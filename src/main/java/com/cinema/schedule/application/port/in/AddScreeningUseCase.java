package com.cinema.schedule.application.port.in;

import com.cinema.schedule.domain.CinemaHallId;
import com.cinema.schedule.domain.MovieId;
import com.cinema.schedule.domain.ScreeningId;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Input port for adding a new screening to the schedule.
 *
 * <p>Requirements: 5.1, 5.2
 */
public interface AddScreeningUseCase {

    ScreeningId add(AddScreeningCommand command);

    record AddScreeningCommand(
        MovieId movieId,
        CinemaHallId cinemaHallId,
        Instant startTime,
        Instant endTime,
        BigDecimal basePrice
    ) {}
}
