package com.cinema.notification.application.port.out;

import com.cinema.identity.domain.UserId;
import com.cinema.notification.domain.Notification;
import com.cinema.notification.domain.NotificationId;

import java.util.List;
import java.util.Optional;

/**
 * Output port for persisting and retrieving {@link Notification} aggregates.
 */
public interface NotificationRepositoryPort {

    void save(Notification notification);

    Optional<Notification> findById(NotificationId id);

    List<Notification> findByUserId(UserId userId, int limit);
}
