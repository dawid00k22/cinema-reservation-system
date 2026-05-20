package com.cinema.schedule.infrastructure;

import com.cinema.booking.application.port.out.ReservationRepositoryPort;
import com.cinema.schedule.application.port.out.BookingAvailabilityCheckPort;
import com.cinema.schedule.domain.ScreeningId;
import org.springframework.stereotype.Component;

/**
 * Adapter for BookingAvailabilityCheckPort.
 * Checks if there are active reservations for a screening using the Booking context's repository.
 */
@Component
public class BookingAvailabilityCheckAdapter implements BookingAvailabilityCheckPort {

    private final ReservationRepositoryPort reservationRepository;

    public BookingAvailabilityCheckAdapter(ReservationRepositoryPort reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    @Override
    public boolean hasActiveReservationsOrTickets(ScreeningId screeningId) {
        return !reservationRepository.findActiveByScreeningId(screeningId).isEmpty();
    }
}
