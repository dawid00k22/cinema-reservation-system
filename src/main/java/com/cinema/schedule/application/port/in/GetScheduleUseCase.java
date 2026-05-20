package com.cinema.schedule.application.port.in;

import com.cinema.schedule.domain.Genre;
import com.cinema.schedule.domain.ScreeningId;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Input port for retrieving the cinema schedule with optional filters.
 *
 * <p>Requirements: 5.6, 7.1–7.6
 */
public interface GetScheduleUseCase {

    List<ScreeningSummary> getSchedule(ScheduleFilter filter);

    record ScheduleFilter(
        Optional<LocalDate> date,
        Optional<String> titleContains,
        Optional<Genre> genre
    ) {
        public static ScheduleFilter empty() {
            return new ScheduleFilter(Optional.empty(), Optional.empty(), Optional.empty());
        }
    }

    record ScreeningSummary(
        ScreeningId screeningId,
        String movieTitle,
        Instant startTime,
        String hallName,
        BigDecimal basePrice
    ) {}
}
