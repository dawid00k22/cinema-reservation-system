package com.cinema.booking.application.port.out;

import com.cinema.booking.domain.SeatId;
import com.cinema.schedule.domain.DiscountRule;
import com.cinema.schedule.domain.ScreeningId;
import com.cinema.shared.domain.Money;

import java.util.List;
import java.util.Set;

/**
 * Output port for querying screening availability from the Schedule context (ACL).
 */
public interface ScreeningAvailabilityPort {

    ScreeningData getScreeningData(ScreeningId screeningId);

    Set<SeatId> getOccupiedSeats(ScreeningId screeningId);

    /**
     * Data transfer object carrying screening information needed by the Booking context.
     */
    record ScreeningData(
        ScreeningId screeningId,
        Money basePrice,
        Set<SeatId> allSeatIds,
        List<DiscountRule> discountRules
    ) {}
}
