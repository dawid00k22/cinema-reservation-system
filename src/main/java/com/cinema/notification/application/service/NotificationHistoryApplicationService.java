package com.cinema.notification.application.service;

import com.cinema.identity.domain.UserId;
import com.cinema.notification.application.port.in.GetNotificationHistoryUseCase;
import com.cinema.notification.application.port.out.NotificationRepositoryPort;

import java.util.List;

/**
 * Application service implementing {@link GetNotificationHistoryUseCase}.
 *
 * <p>Requirements: 14.1
 */
public class NotificationHistoryApplicationService implements GetNotificationHistoryUseCase {

    private static final int MAX_HISTORY = 100;

    private final NotificationRepositoryPort repository;

    public NotificationHistoryApplicationService(NotificationRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    public List<NotificationSummary> getHistory(UserId userId) {
        return repository.findByUserId(userId, MAX_HISTORY).stream()
            .map(n -> new NotificationSummary(
                n.getId(),
                n.getType(),
                n.getSubject(),
                n.getStatus(),
                n.getCreatedAt()
            ))
            .toList();
    }
}
