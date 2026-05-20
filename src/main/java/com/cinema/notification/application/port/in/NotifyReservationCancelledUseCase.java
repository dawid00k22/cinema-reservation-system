package com.cinema.notification.application.port.in;

import com.cinema.booking.domain.ReservationId;
import com.cinema.identity.domain.UserId;

/**
 * Use case for notifying a user that their reservation has been cancelled.
 *
 * <p>Requirements: 10.6
 */
public interface NotifyReservationCancelledUseCase {

    void notify(UserId userId, ReservationId reservationId);
}
