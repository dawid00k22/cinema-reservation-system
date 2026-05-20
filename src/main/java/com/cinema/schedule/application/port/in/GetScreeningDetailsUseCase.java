package com.cinema.schedule.application.port.in;

import com.cinema.schedule.domain.CinemaHall;
import com.cinema.schedule.domain.DiscountRule;
import com.cinema.schedule.domain.Movie;
import com.cinema.schedule.domain.ScreeningId;
import com.cinema.schedule.domain.ScreeningTime;
import com.cinema.schedule.domain.BasePrice;

import java.util.List;

/**
 * Input port for retrieving detailed information about a specific screening.
 *
 * <p>Requirements: 5.7, 5.8, 7.7
 */
public interface GetScreeningDetailsUseCase {

    ScreeningDetails getDetails(ScreeningId screeningId);

    record ScreeningDetails(
        ScreeningId screeningId,
        Movie movie,
        CinemaHall cinemaHall,
        ScreeningTime screeningTime,
        BasePrice basePrice,
        List<DiscountRule> discountRules
    ) {}
}
