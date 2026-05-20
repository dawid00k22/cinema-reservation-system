package com.cinema.notification.application;

import com.cinema.booking.domain.ReservationId;
import com.cinema.booking.domain.TicketId;
import com.cinema.identity.domain.UserId;
import com.cinema.notification.application.port.out.ClockPort;
import com.cinema.notification.application.port.out.InAppNotificationPort;
import com.cinema.notification.application.port.out.NotificationRepositoryPort;
import com.cinema.notification.application.service.NotificationApplicationService;
import com.cinema.notification.domain.Notification;
import com.cinema.notification.domain.NotificationId;
import com.cinema.notification.domain.NotificationRegistered;
import com.cinema.notification.domain.NotificationStatus;
import com.cinema.notification.domain.NotificationType;
import com.cinema.shared.domain.AuthorizationException;
import com.cinema.shared.domain.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link NotificationApplicationService}.
 *
 * <p>Requirements: 14.1–14.4
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("NotificationApplicationService")
class NotificationApplicationServiceTest {

    @Mock private NotificationRepositoryPort repository;
    @Mock private InAppNotificationPort inAppPort;
    @Mock private ClockPort clock;
    @Mock private ApplicationEventPublisher eventPublisher;

    private NotificationApplicationService service;

    private static final Instant NOW = Instant.parse("2024-06-01T10:00:00Z");

    @BeforeEach
    void setUp() {
        when(clock.now()).thenReturn(NOW);
        service = new NotificationApplicationService(repository, inAppPort, clock, eventPublisher);
    }

    // =========================================================================
    // notifyTicketReady
    // =========================================================================

    @Test
    @DisplayName("notifyTicketReady saves notification with TICKET_READY type and UNREAD status")
    void notifyTicketReady_savesNotificationWithCorrectTypeAndStatus() {
        UserId userId = UserId.generate();
        TicketId ticketId = TicketId.generate();
        ReservationId reservationId = ReservationId.generate();

        service.notify(userId, ticketId, reservationId);

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(repository).save(captor.capture());

        Notification saved = captor.getValue();
        assertThat(saved.getType()).isEqualTo(NotificationType.TICKET_READY);
        assertThat(saved.getStatus()).isEqualTo(NotificationStatus.UNREAD);
        assertThat(saved.getUserId()).isEqualTo(userId);
        assertThat(saved.getCreatedAt()).isEqualTo(NOW);
    }

    @Test
    @DisplayName("notifyTicketReady publishes NotificationRegistered event")
    void notifyTicketReady_publishesNotificationRegisteredEvent() {
        UserId userId = UserId.generate();
        TicketId ticketId = TicketId.generate();
        ReservationId reservationId = ReservationId.generate();

        service.notify(userId, ticketId, reservationId);

        ArgumentCaptor<NotificationRegistered> eventCaptor =
            ArgumentCaptor.forClass(NotificationRegistered.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());

        NotificationRegistered event = eventCaptor.getValue();
        assertThat(event.userId()).isEqualTo(userId);
        assertThat(event.type()).isEqualTo(NotificationType.TICKET_READY);
        assertThat(event.createdAt()).isEqualTo(NOW);
    }

    // =========================================================================
    // notifyReservationCancelled
    // =========================================================================

    @Test
    @DisplayName("notifyReservationCancelled saves notification with RESERVATION_CANCELLED type")
    void notifyReservationCancelled_savesNotificationWithCorrectType() {
        UserId userId = UserId.generate();
        ReservationId reservationId = ReservationId.generate();

        service.notify(userId, reservationId);

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(repository).save(captor.capture());

        Notification saved = captor.getValue();
        assertThat(saved.getType()).isEqualTo(NotificationType.RESERVATION_CANCELLED);
        assertThat(saved.getStatus()).isEqualTo(NotificationStatus.UNREAD);
        assertThat(saved.getUserId()).isEqualTo(userId);
    }

    // =========================================================================
    // markRead
    // =========================================================================

    @Test
    @DisplayName("markRead on own notification transitions status to READ and saves")
    void markRead_ownNotification_transitionsToReadAndSaves() {
        UserId userId = UserId.generate();
        Notification notification = Notification.create(
            userId, NotificationType.WELCOME, "Welcome", "Welcome body", NOW.minusSeconds(60));
        NotificationId notificationId = notification.getId();

        when(repository.findById(notificationId)).thenReturn(Optional.of(notification));

        service.markRead(notificationId, userId);

        assertThat(notification.getStatus()).isEqualTo(NotificationStatus.READ);
        verify(repository).save(notification);
    }

    @Test
    @DisplayName("markRead with wrong owner throws AuthorizationException and does not save")
    void markRead_wrongOwner_throwsAuthorizationException() {
        UserId owner = UserId.generate();
        UserId otherUser = UserId.generate();
        Notification notification = Notification.create(
            owner, NotificationType.WELCOME, "Welcome", "Welcome body", NOW.minusSeconds(60));
        NotificationId notificationId = notification.getId();

        when(repository.findById(notificationId)).thenReturn(Optional.of(notification));

        assertThatThrownBy(() -> service.markRead(notificationId, otherUser))
            .isInstanceOf(AuthorizationException.class);

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("markRead with unknown id throws NotFoundException")
    void markRead_unknownId_throwsNotFoundException() {
        NotificationId unknownId = NotificationId.generate();
        when(repository.findById(unknownId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.markRead(unknownId, UserId.generate()))
            .isInstanceOf(NotFoundException.class);
    }
}
