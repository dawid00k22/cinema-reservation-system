package com.cinema.notification.application.port.in;

import com.cinema.booking.domain.ReservationId;
import com.cinema.identity.domain.UserId;

/**
 * Use case for notifying a user that their reservation has expired.
 *
 * <p>Requirements: 9.4
 */
public interface NotifyReservationExpiredUseCase {

    void notify(UserId userId, ReservationId reservationId);
}
