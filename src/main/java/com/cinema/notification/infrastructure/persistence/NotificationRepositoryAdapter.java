package com.cinema.notification.infrastructure.persistence;

import com.cinema.identity.domain.UserId;
import com.cinema.notification.application.port.out.NotificationRepositoryPort;
import com.cinema.notification.domain.Notification;
import com.cinema.notification.domain.NotificationId;
import com.cinema.notification.domain.NotificationStatus;
import com.cinema.notification.domain.NotificationType;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * JPA adapter implementing {@link NotificationRepositoryPort}.
 *
 * <p>Requirements: 14.1–14.4
 */
@Component
public class NotificationRepositoryAdapter implements NotificationRepositoryPort {

    private final NotificationJpaRepository jpaRepository;

    public NotificationRepositoryAdapter(NotificationJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void save(Notification notification) {
        NotificationJpaEntity entity = toEntity(notification);
        jpaRepository.save(entity);
    }

    @Override
    public Optional<Notification> findById(NotificationId id) {
        return jpaRepository.findById(id.value()).map(this::toDomain);
    }

    @Override
    public List<Notification> findByUserId(UserId userId, int limit) {
        return jpaRepository
            .findByUserIdOrderByCreatedAtDesc(userId.value(), PageRequest.of(0, limit))
            .stream()
            .map(this::toDomain)
            .toList();
    }

    // -------------------------------------------------------------------------
    // Mapping helpers
    // -------------------------------------------------------------------------

    private NotificationJpaEntity toEntity(Notification n) {
        return new NotificationJpaEntity(
            n.getId().value(),
            n.getUserId().value(),
            n.getType().name(),
            n.getSubject(),
            n.getMessageBody(),
            n.getStatus().name(),
            n.getCreatedAt(),
            n.getReadAt()
        );
    }

    private Notification toDomain(NotificationJpaEntity e) {
        return Notification.reconstitute(
            new NotificationId(e.getId()),
            new UserId(e.getUserId()),
            NotificationType.valueOf(e.getType()),
            e.getSubject(),
            e.getMessageBody(),
            NotificationStatus.valueOf(e.getStatus()),
            e.getCreatedAt(),
            e.getReadAt()
        );
    }
}
