package com.cinema.schedule.application.port.in;

import com.cinema.schedule.domain.ScreeningId;

import java.math.BigDecimal;

/**
 * Input port for setting the base price of a screening.
 *
 * <p>Requirements: 6.1–6.3
 */
public interface SetScreeningPriceUseCase {

    void setPrice(ScreeningId screeningId, BigDecimal price);
}
