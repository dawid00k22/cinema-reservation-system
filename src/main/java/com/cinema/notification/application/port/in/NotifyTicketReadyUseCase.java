package com.cinema.notification.application.port.in;

import com.cinema.booking.domain.ReservationId;
import com.cinema.booking.domain.TicketId;
import com.cinema.identity.domain.UserId;

/**
 * Use case for notifying a user that their ticket is ready.
 *
 * <p>Requirements: 12.6
 */
public interface NotifyTicketReadyUseCase {

    void notify(UserId userId, TicketId ticketId, ReservationId reservationId);
}
