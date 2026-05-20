package com.cinema.notification.domain;

import com.cinema.identity.domain.UserId;

import java.time.Instant;

/**
 * Domain event emitted when a new notification is registered.
 *
 * <p>Requirements: 15.5
 */
public record NotificationRegistered(
    NotificationId notificationId,
    UserId userId,
    NotificationType type,
    Instant createdAt
) {}
