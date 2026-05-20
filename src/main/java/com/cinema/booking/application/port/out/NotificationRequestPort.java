package com.cinema.booking.application.port.out;

import com.cinema.booking.domain.ReservationId;
import com.cinema.booking.domain.TicketId;
import com.cinema.identity.domain.UserId;

/**
 * Output port for sending booking-related notifications.
 */
public interface NotificationRequestPort {

    void notifyTicketReady(UserId userId, TicketId ticketId, ReservationId reservationId);

    void notifyReservationCancelled(UserId userId, ReservationId reservationId);

    void notifyReservationExpired(UserId userId, ReservationId reservationId);

    void notifyReservationConfirmed(UserId userId, ReservationId reservationId);
}
