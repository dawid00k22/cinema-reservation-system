package com.cinema.notification.application.service;

import com.cinema.booking.domain.ReservationId;
import com.cinema.booking.domain.TicketId;
import com.cinema.identity.domain.UserId;
import com.cinema.notification.application.port.in.MarkNotificationReadUseCase;
import com.cinema.notification.application.port.in.NotifyReservationCancelledUseCase;
import com.cinema.notification.application.port.in.NotifyTicketReadyUseCase;
import com.cinema.notification.application.port.in.RegisterPaymentConfirmationUseCase;
import com.cinema.notification.application.port.out.ClockPort;
import com.cinema.notification.application.port.out.InAppNotificationPort;
import com.cinema.notification.application.port.out.NotificationRepositoryPort;
import com.cinema.notification.domain.Notification;
import com.cinema.notification.domain.NotificationId;
import com.cinema.notification.domain.NotificationRegistered;
import com.cinema.notification.domain.NotificationType;
import com.cinema.payment.domain.PaymentId;
import com.cinema.shared.domain.AuthorizationException;
import com.cinema.shared.domain.NotFoundException;
import org.springframework.context.ApplicationEventPublisher;

/**
 * Application service implementing all notification use cases except history retrieval.
 *
 * <p>Requirements: 1.7, 3.6, 3.7, 9.4, 10.6, 11.10, 11.11, 12.6, 14.3, 14.4
 */
public class NotificationApplicationService
        implements NotifyTicketReadyUseCase,
                   RegisterPaymentConfirmationUseCase,
                   NotifyReservationCancelledUseCase,
                   MarkNotificationReadUseCase {

    private final NotificationRepositoryPort repository;
    private final InAppNotificationPort inAppPort;
    private final ClockPort clock;
    private final ApplicationEventPublisher eventPublisher;

    public NotificationApplicationService(NotificationRepositoryPort repository,
                                          InAppNotificationPort inAppPort,
                                          ClockPort clock,
                                          ApplicationEventPublisher eventPublisher) {
        this.repository = repository;
        this.inAppPort = inAppPort;
        this.clock = clock;
        this.eventPublisher = eventPublisher;
    }

    // -------------------------------------------------------------------------
    // NotifyTicketReadyUseCase
    // -------------------------------------------------------------------------

    @Override
    public void notify(UserId userId, TicketId ticketId, ReservationId reservationId) {
        String subject = "Your ticket is ready";
        String body = "Your ticket (id: " + ticketId.value() + ") for reservation "
            + reservationId.value() + " is ready. You can view it in the My Tickets panel.";
        registerAndDeliver(userId, NotificationType.TICKET_READY, subject, body);
    }

    // -------------------------------------------------------------------------
    // RegisterPaymentConfirmationUseCase
    // -------------------------------------------------------------------------

    @Override
    public void register(UserId userId, PaymentId paymentId, ReservationId reservationId) {
        String subject = "Payment accepted";
        String body = "Your payment (id: " + paymentId.value() + ") for reservation "
            + reservationId.value() + " has been accepted.";
        registerAndDeliver(userId, NotificationType.PAYMENT_ACCEPTED, subject, body);
    }

    // -------------------------------------------------------------------------
    // NotifyReservationCancelledUseCase
    // -------------------------------------------------------------------------

    @Override
    public void notify(UserId userId, ReservationId reservationId) {
        String subject = "Reservation cancelled";
        String body = "Your reservation (id: " + reservationId.value() + ") has been cancelled.";
        registerAndDeliver(userId, NotificationType.RESERVATION_CANCELLED, subject, body);
    }

    // -------------------------------------------------------------------------
    // NotifyReservationExpiredUseCase
    // -------------------------------------------------------------------------

    // Note: both NotifyReservationCancelledUseCase and NotifyReservationExpiredUseCase
    // have the same method signature notify(UserId, ReservationId). We implement them
    // via separate named methods called from the event listeners.

    /**
     * Notifies the user that their reservation has expired.
     * Called by {@link com.cinema.notification.infrastructure.event.BookingEventListener}.
     */
    public void notifyExpired(UserId userId, ReservationId reservationId) {
        String subject = "Reservation expired";
        String body = "Your reservation (id: " + reservationId.value()
            + ") has expired and the seats have been released.";
        registerAndDeliver(userId, NotificationType.RESERVATION_EXPIRED, subject, body);
    }

    /**
     * Notifies the user of a welcome message after registration.
     * Called by {@link com.cinema.notification.infrastructure.event.IdentityEventListener}.
     */
    public void notifyWelcome(UserId userId) {
        String subject = "Welcome to Cinema!";
        String body = "Welcome! Your account has been created successfully.";
        registerAndDeliver(userId, NotificationType.WELCOME, subject, body);
    }

    /**
     * Notifies the user that their password has been changed.
     * Called by {@link com.cinema.notification.infrastructure.event.IdentityEventListener}.
     */
    public void notifyPasswordChanged(UserId userId) {
        String subject = "Password changed";
        String body = "Your password has been changed successfully. "
            + "If you did not make this change, please contact support immediately.";
        registerAndDeliver(userId, NotificationType.SECURITY_PASSWORD_CHANGE, subject, body);
    }

    /**
     * Notifies the user that their profile has been changed.
     * Called by {@link com.cinema.notification.infrastructure.event.IdentityEventListener}.
     */
    public void notifyProfileChanged(UserId userId) {
        String subject = "Profile updated";
        String body = "Your profile information has been updated.";
        registerAndDeliver(userId, NotificationType.SECURITY_PROFILE_CHANGE, subject, body);
    }

    /**
     * Notifies the user that their payment was rejected.
     * Called by {@link com.cinema.notification.infrastructure.event.PaymentEventListener}.
     */
    public void notifyPaymentRejected(UserId userId, PaymentId paymentId,
                                      ReservationId reservationId) {
        String subject = "Payment rejected";
        String body = "Your payment (id: " + paymentId.value() + ") for reservation "
            + reservationId.value() + " has been rejected.";
        registerAndDeliver(userId, NotificationType.PAYMENT_REJECTED, subject, body);
    }

    // -------------------------------------------------------------------------
    // MarkNotificationReadUseCase
    // -------------------------------------------------------------------------

    @Override
    public void markRead(NotificationId notificationId, UserId requestingUserId) {
        Notification notification = repository.findById(notificationId)
            .orElseThrow(() -> NotFoundException.of("Notification", notificationId.value()));

        if (!notification.getUserId().equals(requestingUserId)) {
            throw AuthorizationException.resourceOwnershipViolation("notification");
        }

        notification.markRead(clock.now());
        repository.save(notification);
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private void registerAndDeliver(UserId userId, NotificationType type,
                                    String subject, String body) {
        Notification notification = Notification.create(userId, type, subject, body, clock.now());
        repository.save(notification);
        inAppPort.deliver(notification);
        eventPublisher.publishEvent(new NotificationRegistered(
            notification.getId(), notification.getUserId(),
            notification.getType(), notification.getCreatedAt()));
    }
}
