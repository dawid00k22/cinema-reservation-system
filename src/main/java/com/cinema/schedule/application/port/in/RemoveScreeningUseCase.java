package com.cinema.schedule.application.port.in;

import com.cinema.schedule.domain.ScreeningId;

/**
 * Input port for removing (cancelling) a screening.
 *
 * <p>Requirements: 5.4, 5.5
 */
public interface RemoveScreeningUseCase {

    void remove(ScreeningId screeningId);
}
