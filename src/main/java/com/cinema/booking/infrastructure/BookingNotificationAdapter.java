package com.cinema.booking.infrastructure;

import com.cinema.booking.application.port.out.NotificationRequestPort;
import com.cinema.booking.domain.ReservationId;
import com.cinema.booking.domain.TicketId;
import com.cinema.identity.domain.UserId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Log-only adapter for booking notifications.
 * Notifications are logged but not delivered to any external system.
 *
 * <p>Requirements: 9.4, 10.6, 12.6
 */
@Component
public class BookingNotificationAdapter implements NotificationRequestPort {

    private static final Logger log = LoggerFactory.getLogger(BookingNotificationAdapter.class);

    @Override
    public void notifyTicketReady(UserId userId, TicketId ticketId, ReservationId reservationId) {
        log.info("Ticket ready: userId={}, ticketId={}, reservationId={}",
            userId, ticketId, reservationId);
    }

    @Override
    public void notifyReservationCancelled(UserId userId, ReservationId reservationId) {
        log.info("Reservation cancelled: userId={}, reservationId={}", userId, reservationId);
    }

    @Override
    public void notifyReservationExpired(UserId userId, ReservationId reservationId) {
        log.info("Reservation expired: userId={}, reservationId={}", userId, reservationId);
    }

    @Override
    public void notifyReservationConfirmed(UserId userId, ReservationId reservationId) {
        log.info("Reservation confirmed: userId={}, reservationId={}", userId, reservationId);
    }
}
