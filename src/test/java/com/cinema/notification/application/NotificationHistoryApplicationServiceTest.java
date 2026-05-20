package com.cinema.notification.application;

import com.cinema.identity.domain.UserId;
import com.cinema.notification.application.port.in.GetNotificationHistoryUseCase.NotificationSummary;
import com.cinema.notification.application.port.out.NotificationRepositoryPort;
import com.cinema.notification.application.service.NotificationHistoryApplicationService;
import com.cinema.notification.domain.Notification;
import com.cinema.notification.domain.NotificationStatus;
import com.cinema.notification.domain.NotificationType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link NotificationHistoryApplicationService}.
 *
 * <p>Requirements: 14.1
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("NotificationHistoryApplicationService")
class NotificationHistoryApplicationServiceTest {

    @Mock private NotificationRepositoryPort repository;

    private NotificationHistoryApplicationService service;

    @BeforeEach
    void setUp() {
        service = new NotificationHistoryApplicationService(repository);
    }

    @Test
    @DisplayName("getHistory returns up to 100 notifications ordered by createdAt desc")
    void getHistory_returnsNotificationsOrderedByCreatedAtDesc() {
        UserId userId = UserId.generate();
        Instant now = Instant.now();

        Notification n1 = Notification.create(userId, NotificationType.WELCOME,
            "Welcome", "Body", now.minusSeconds(120));
        Notification n2 = Notification.create(userId, NotificationType.TICKET_READY,
            "Ticket ready", "Body", now.minusSeconds(60));
        Notification n3 = Notification.create(userId, NotificationType.PAYMENT_ACCEPTED,
            "Payment accepted", "Body", now);

        // Repository returns them in desc order (most recent first)
        List<Notification> repoResult = List.of(n3, n2, n1);
        when(repository.findByUserId(eq(userId), eq(100))).thenReturn(repoResult);

        List<NotificationSummary> history = service.getHistory(userId);

        assertThat(history).hasSize(3);
        assertThat(history.get(0).type()).isEqualTo(NotificationType.PAYMENT_ACCEPTED);
        assertThat(history.get(1).type()).isEqualTo(NotificationType.TICKET_READY);
        assertThat(history.get(2).type()).isEqualTo(NotificationType.WELCOME);

        // Verify summary fields
        NotificationSummary first = history.get(0);
        assertThat(first.notificationId()).isEqualTo(n3.getId());
        assertThat(first.subject()).isEqualTo("Payment accepted");
        assertThat(first.status()).isEqualTo(NotificationStatus.UNREAD);
        assertThat(first.createdAt()).isEqualTo(now);
    }

    @Test
    @DisplayName("getHistory returns empty list when user has no notifications")
    void getHistory_noNotifications_returnsEmptyList() {
        UserId userId = UserId.generate();
        when(repository.findByUserId(eq(userId), eq(100))).thenReturn(List.of());

        List<NotificationSummary> history = service.getHistory(userId);

        assertThat(history).isEmpty();
    }

    @Test
    @DisplayName("getHistory requests at most 100 notifications from repository")
    void getHistory_requestsAtMost100FromRepository() {
        UserId userId = UserId.generate();
        Instant now = Instant.now();

        // Create 105 notifications
        List<Notification> notifications = new ArrayList<>();
        for (int i = 0; i < 105; i++) {
            notifications.add(Notification.create(userId, NotificationType.WELCOME,
                "Subject " + i, "Body", now.minusSeconds(i)));
        }
        // Repository enforces the limit — return only 100
        List<Notification> limited = notifications.subList(0, 100);
        when(repository.findByUserId(eq(userId), eq(100))).thenReturn(limited);

        List<NotificationSummary> history = service.getHistory(userId);

        assertThat(history).hasSize(100);
    }
}
