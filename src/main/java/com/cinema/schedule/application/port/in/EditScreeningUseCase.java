package com.cinema.schedule.application.port.in;

import com.cinema.schedule.domain.CinemaHallId;
import com.cinema.schedule.domain.ScreeningId;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Input port for editing an existing screening.
 *
 * <p>Requirements: 5.3
 */
public interface EditScreeningUseCase {

    void edit(EditScreeningCommand command);

    record EditScreeningCommand(
        ScreeningId screeningId,
        Instant startTime,
        Instant endTime,
        CinemaHallId cinemaHallId,
        BigDecimal basePrice
    ) {}
}
