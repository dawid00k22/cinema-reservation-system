package com.cinema.notification.domain;

import com.cinema.identity.domain.UserId;

import java.time.Instant;
import java.util.Objects;

/**
 * Aggregate root representing an in-app notification for a user.
 *
 * <p>Requirements: 14.1–14.4
 */
public class Notification {

    private final NotificationId id;
    private final UserId userId;
    private final NotificationType type;
    private final String subject;
    private final String messageBody;
    private NotificationStatus status;
    private final Instant createdAt;
    private Instant readAt;

    private Notification(NotificationId id, UserId userId, NotificationType type,
                         String subject, String messageBody, NotificationStatus status,
                         Instant createdAt, Instant readAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.userId = Objects.requireNonNull(userId, "userId must not be null");
        this.type = Objects.requireNonNull(type, "type must not be null");
        this.subject = Objects.requireNonNull(subject, "subject must not be null");
        this.messageBody = Objects.requireNonNull(messageBody, "messageBody must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.readAt = readAt;
    }

    /**
     * Factory method — creates a new UNREAD notification with a generated id and createdAt=now.
     */
    public static Notification create(UserId userId, NotificationType type,
                                      String subject, String messageBody, Instant now) {
        return new Notification(
            NotificationId.generate(),
            userId,
            type,
            subject,
            messageBody,
            NotificationStatus.UNREAD,
            now,
            null
        );
    }

    /**
     * Reconstitution factory — restores a notification from persistence.
     */
    public static Notification reconstitute(NotificationId id, UserId userId,
                                            NotificationType type, String subject,
                                            String messageBody, NotificationStatus status,
                                            Instant createdAt, Instant readAt) {
        return new Notification(id, userId, type, subject, messageBody, status, createdAt, readAt);
    }

    /**
     * Transitions status from UNREAD to READ and records readAt.
     * Idempotent: if already READ, this is a no-op.
     */
    public void markRead(Instant now) {
        if (this.status == NotificationStatus.UNREAD) {
            this.status = NotificationStatus.READ;
            this.readAt = now;
        }
    }

    // -------------------------------------------------------------------------
    // Getters
    // -------------------------------------------------------------------------

    public NotificationId getId() { return id; }
    public UserId getUserId() { return userId; }
    public NotificationType getType() { return type; }
    public String getSubject() { return subject; }
    public String getMessageBody() { return messageBody; }
    public NotificationStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getReadAt() { return readAt; }
}
