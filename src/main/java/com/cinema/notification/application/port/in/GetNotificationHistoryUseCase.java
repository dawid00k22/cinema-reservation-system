package com.cinema.notification.application.port.in;

import com.cinema.identity.domain.UserId;
import com.cinema.notification.domain.NotificationId;
import com.cinema.notification.domain.NotificationStatus;
import com.cinema.notification.domain.NotificationType;

import java.time.Instant;
import java.util.List;

/**
 * Use case for retrieving a user's notification history.
 *
 * <p>Requirements: 14.1
 */
public interface GetNotificationHistoryUseCase {

    List<NotificationSummary> getHistory(UserId userId);

    record NotificationSummary(
        NotificationId notificationId,
        NotificationType type,
        String subject,
        NotificationStatus status,
        Instant createdAt
    ) {}
}
