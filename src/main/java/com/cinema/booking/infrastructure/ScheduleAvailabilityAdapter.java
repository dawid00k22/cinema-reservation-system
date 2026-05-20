package com.cinema.booking.infrastructure;

import com.cinema.booking.application.port.out.ReservationRepositoryPort;
import com.cinema.booking.application.port.out.ScreeningAvailabilityPort;
import com.cinema.booking.domain.ReservedSeat;
import com.cinema.booking.domain.SeatId;
import com.cinema.schedule.application.port.in.GetScreeningDetailsUseCase;
import com.cinema.schedule.domain.ScreeningId;
import com.cinema.shared.domain.Money;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Anti-Corruption Layer adapter that translates between the Booking context's
 * ScreeningAvailabilityPort and the Schedule Management context's use cases.
 *
 * <p>Uses in-process calls to ScheduleApplicationService beans.
 *
 * <p>Requirements: 8.1, 8.5
 */
@Component
public class ScheduleAvailabilityAdapter implements ScreeningAvailabilityPort {

    private final GetScreeningDetailsUseCase getScreeningDetailsUseCase;
    private final ReservationRepositoryPort reservationRepository;

    public ScheduleAvailabilityAdapter(GetScreeningDetailsUseCase getScreeningDetailsUseCase,
                                       ReservationRepositoryPort reservationRepository) {
        this.getScreeningDetailsUseCase = getScreeningDetailsUseCase;
        this.reservationRepository = reservationRepository;
    }

    @Override
    public ScreeningData getScreeningData(ScreeningId screeningId) {
        GetScreeningDetailsUseCase.ScreeningDetails details =
            getScreeningDetailsUseCase.getDetails(screeningId);

        // Map schedule SeatIds to booking SeatIds (same UUID, different type)
        Set<SeatId> allSeatIds = details.cinemaHall().getSeats().stream()
            .map(seat -> new SeatId(seat.getId().value()))
            .collect(Collectors.toSet());

        Money basePrice = details.basePrice().money();

        return new ScreeningData(screeningId, basePrice, allSeatIds, details.discountRules());
    }

    @Override
    public Set<SeatId> getOccupiedSeats(ScreeningId screeningId) {
        // Occupied seats = seats in PENDING or CONFIRMED reservations for this screening
        return reservationRepository.findActiveByScreeningId(screeningId).stream()
            .flatMap(reservation -> reservation.getSeats().stream())
            .map(ReservedSeat::getSeatId)
            .collect(Collectors.toSet());
    }
}
