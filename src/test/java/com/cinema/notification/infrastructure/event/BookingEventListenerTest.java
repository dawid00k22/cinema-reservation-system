package com.cinema.notification.infrastructure.event;

import com.cinema.booking.domain.ReservationCancelled;
import com.cinema.booking.domain.ReservationExpired;
import com.cinema.booking.domain.ReservationId;
import com.cinema.booking.domain.TicketGenerated;
import com.cinema.booking.domain.TicketId;
import com.cinema.identity.domain.UserId;
import com.cinema.notification.application.service.NotificationApplicationService;
import com.cinema.schedule.domain.ScreeningId;
import com.cinema.shared.infrastructure.event.DeadLetterStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.UUID;

import static org.mockito.Mockito.verify;

/**
 * Unit tests for BookingEventListener — verifies correct delegation to NotificationApplicationService.
 */
@ExtendWith(MockitoExtension.class)
class BookingEventListenerTest {

    @Mock
    private NotificationApplicationService notificationService;

    private BookingEventListener listener;

    @BeforeEach
    void setUp() {
        DeadLetterStore deadLetterStore = new DeadLetterStore();
        listener = new BookingEventListener(notificationService, deadLetterStore);
    }

    @Test
    void onReservationCancelled_callsNotifyReservationCancelled() {
        UserId userId = new UserId(UUID.randomUUID());
        ReservationId reservationId = new ReservationId(UUID.randomUUID());
        ScreeningId screeningId = new ScreeningId(UUID.randomUUID());
        ReservationCancelled event = new ReservationCancelled(reservationId, userId, screeningId, Instant.now());

        listener.onReservationCancelled(event);

        verify(notificationService).notify(userId, reservationId);
    }

    @Test
    void onReservationExpired_callsNotifyExpired() {
        UserId userId = new UserId(UUID.randomUUID());
        ReservationId reservationId = new ReservationId(UUID.randomUUID());
        ScreeningId screeningId = new ScreeningId(UUID.randomUUID());
        ReservationExpired event = new ReservationExpired(reservationId, userId, screeningId, Instant.now());

        listener.onReservationExpired(event);

        verify(notificationService).notifyExpired(userId, reservationId);
    }

    @Test
    void onTicketGenerated_callsNotifyTicketReady() {
        UserId userId = new UserId(UUID.randomUUID());
        ReservationId reservationId = new ReservationId(UUID.randomUUID());
        TicketId ticketId = new TicketId(UUID.randomUUID());
        TicketGenerated event = new TicketGenerated(ticketId, reservationId, userId, Instant.now());

        listener.onTicketGenerated(event);

        verify(notificationService).notify(userId, ticketId, reservationId);
    }
}
