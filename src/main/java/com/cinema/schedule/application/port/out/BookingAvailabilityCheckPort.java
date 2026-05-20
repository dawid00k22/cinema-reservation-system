package com.cinema.schedule.application.port.out;

import com.cinema.schedule.domain.ScreeningId;

/**
 * Output port for checking booking availability (Anti-Corruption Layer to Booking Context).
 */
public interface BookingAvailabilityCheckPort {

    boolean hasActiveReservationsOrTickets(ScreeningId screeningId);
}
