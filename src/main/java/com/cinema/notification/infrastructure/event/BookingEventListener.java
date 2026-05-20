package com.cinema.notification.infrastructure.event;

import com.cinema.booking.domain.ReservationCancelled;
import com.cinema.booking.domain.ReservationExpired;
import com.cinema.booking.domain.TicketGenerated;
import com.cinema.notification.application.service.NotificationApplicationService;
import com.cinema.shared.infrastructure.event.DeadLetterStore;
import com.cinema.shared.infrastructure.event.RetryableEventListener;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Listens to Booking Context domain events and delegates to the Notification service.
 * Extends {@link RetryableEventListener} for automatic retry and dead-letter handling.
 *
 * <p>Requirements: 9.4, 10.6, 12.6
 */
@Component
public class BookingEventListener extends RetryableEventListener {

    private final NotificationApplicationService notificationService;

    public BookingEventListener(NotificationApplicationService notificationService,
                                DeadLetterStore deadLetterStore) {
        super(deadLetterStore);
        this.notificationService = notificationService;
    }

    @EventListener
    public void onReservationCancelled(ReservationCancelled event) {
        handleWithRetry(event, () ->
            notificationService.notify(event.userId(), event.reservationId()));
    }

    @EventListener
    public void onReservationExpired(ReservationExpired event) {
        handleWithRetry(event, () ->
            notificationService.notifyExpired(event.userId(), event.reservationId()));
    }

    @EventListener
    public void onTicketGenerated(TicketGenerated event) {
        handleWithRetry(event, () ->
            notificationService.notify(event.userId(), event.ticketId(), event.reservationId()));
    }
}
