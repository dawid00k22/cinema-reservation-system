package com.cinema.booking.application.port.in;

import com.cinema.booking.domain.ReservationId;
import com.cinema.identity.domain.UserId;

/**
 * Input port for cancelling a reservation.
 *
 * <p>Requirements: 10.1–10.6
 */
public interface CancelReservationUseCase {

    void cancel(CancelReservationCommand command);

    record CancelReservationCommand(
        ReservationId reservationId,
        UserId requestingUserId
    ) {}
}
