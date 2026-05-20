package com.cinema.booking.application.port.in;

import com.cinema.booking.domain.ReservationId;
import com.cinema.booking.domain.ReservationStatus;
import com.cinema.booking.domain.ReservedSeat;
import com.cinema.identity.domain.UserId;
import com.cinema.schedule.domain.ScreeningId;
import com.cinema.shared.domain.Money;

import java.time.Instant;
import java.util.List;

/**
 * Input port for retrieving reservation details.
 *
 * <p>Requirements: 8.7
 */
public interface GetReservationDetailsUseCase {

    ReservationDetails getDetails(ReservationId reservationId, UserId requestingUserId);

    record ReservationDetails(
        ReservationId reservationId,
        ScreeningId screeningId,
        ReservationStatus status,
        Money totalPrice,
        Instant expiresAt,
        List<ReservedSeat> seats
    ) {}
}
