package com.cinema.notification.infrastructure;

import com.cinema.identity.domain.UserId;
import com.cinema.notification.domain.Notification;
import com.cinema.notification.domain.NotificationId;
import com.cinema.notification.domain.NotificationStatus;
import com.cinema.notification.domain.NotificationType;
import com.cinema.notification.infrastructure.persistence.NotificationRepositoryAdapter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for {@link NotificationRepositoryAdapter} using H2 in-memory database.
 *
 * <p>Requirements: 14.1–14.4
 */
@DataJpaTest
@ActiveProfiles("test")
@Import(NotificationRepositoryAdapter.class)
@DisplayName("NotificationRepositoryAdapter")
class NotificationRepositoryAdapterTest {

    @Autowired
    private NotificationRepositoryAdapter repository;

    private static final Instant BASE_TIME = Instant.parse("2024-06-01T10:00:00Z");

    private Notification buildNotification(UserId userId, NotificationType type, Instant createdAt) {
        return Notification.create(userId, type, "Subject for " + type, "Body for " + type, createdAt);
    }

    // =========================================================================
    // save + findById
    // =========================================================================

    @Test
    @DisplayName("save() then findById() returns the same notification")
    void saveAndFindById_returnsSameNotification() {
        UserId userId = UserId.generate();
        Notification notification = buildNotification(userId, NotificationType.WELCOME, BASE_TIME);

        repository.save(notification);
        Optional<Notification> found = repository.findById(notification.getId());

        assertThat(found).isPresent();
        Notification loaded = found.get();
        assertThat(loaded.getId()).isEqualTo(notification.getId());
        assertThat(loaded.getUserId()).isEqualTo(userId);
        assertThat(loaded.getType()).isEqualTo(NotificationType.WELCOME);
        assertThat(loaded.getStatus()).isEqualTo(NotificationStatus.UNREAD);
        assertThat(loaded.getSubject()).isEqualTo("Subject for WELCOME");
        assertThat(loaded.getReadAt()).isNull();
    }

    @Test
    @DisplayName("findById() returns empty for unknown id")
    void findById_unknownId_returnsEmpty() {
        Optional<Notification> found = repository.findById(NotificationId.generate());
        assertThat(found).isEmpty();
    }

    // =========================================================================
    // findByUserId
    // =========================================================================

    @Test
    @DisplayName("findByUserId returns notifications ordered by createdAt desc")
    void findByUserId_returnsNotificationsOrderedByCreatedAtDesc() {
        UserId userId = UserId.generate();

        Notification n1 = buildNotification(userId, NotificationType.WELCOME,
            BASE_TIME.minusSeconds(120));
        Notification n2 = buildNotification(userId, NotificationType.TICKET_READY,
            BASE_TIME.minusSeconds(60));
        Notification n3 = buildNotification(userId, NotificationType.PAYMENT_ACCEPTED,
            BASE_TIME);

        repository.save(n1);
        repository.save(n2);
        repository.save(n3);

        List<Notification> result = repository.findByUserId(userId, 100);

        assertThat(result).hasSize(3);
        // Most recent first
        assertThat(result.get(0).getId()).isEqualTo(n3.getId());
        assertThat(result.get(1).getId()).isEqualTo(n2.getId());
        assertThat(result.get(2).getId()).isEqualTo(n1.getId());
    }

    @Test
    @DisplayName("findByUserId returns at most 100 even if more exist")
    void findByUserId_returnsAtMost100EvenIfMoreExist() {
        UserId userId = UserId.generate();

        // Save 105 notifications
        for (int i = 0; i < 105; i++) {
            Notification n = buildNotification(userId, NotificationType.WELCOME,
                BASE_TIME.minusSeconds(i));
            repository.save(n);
        }

        List<Notification> result = repository.findByUserId(userId, 100);

        assertThat(result).hasSize(100);
    }

    @Test
    @DisplayName("findByUserId returns empty list for user with no notifications")
    void findByUserId_noNotifications_returnsEmptyList() {
        UserId userId = UserId.generate();
        List<Notification> result = repository.findByUserId(userId, 100);
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("findByUserId does not return notifications belonging to other users")
    void findByUserId_doesNotReturnOtherUsersNotifications() {
        UserId userId = UserId.generate();
        UserId otherUserId = UserId.generate();

        repository.save(buildNotification(userId, NotificationType.WELCOME, BASE_TIME));
        repository.save(buildNotification(otherUserId, NotificationType.TICKET_READY, BASE_TIME));

        List<Notification> result = repository.findByUserId(userId, 100);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getUserId()).isEqualTo(userId);
    }

    // =========================================================================
    // markRead persistence
    // =========================================================================

    @Test
    @DisplayName("save after markRead persists READ status and readAt")
    void save_afterMarkRead_persistsReadStatusAndReadAt() {
        UserId userId = UserId.generate();
        Notification notification = buildNotification(userId, NotificationType.WELCOME, BASE_TIME);
        repository.save(notification);

        notification.markRead(BASE_TIME.plusSeconds(30));
        repository.save(notification);

        Optional<Notification> found = repository.findById(notification.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getStatus()).isEqualTo(NotificationStatus.READ);
        assertThat(found.get().getReadAt()).isEqualTo(BASE_TIME.plusSeconds(30));
    }
}
