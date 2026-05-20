package com.cinema.notification.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * JPA entity for persisting {@link com.cinema.notification.domain.Notification} aggregates.
 *
 * <p>Maps to the {@code notifications} table (H2 flat schema, V5 migration).
 */
@Entity
@Table(name = "notifications", schema = "notification")
public class NotificationJpaEntity {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "type", nullable = false, length = 50)
    private String type;

    @Column(name = "subject", nullable = false, length = 255)
    private String subject;

    @Column(name = "message_body", nullable = false, columnDefinition = "TEXT")
    private String messageBody;

    @Column(name = "status", nullable = false, length = 10)
    private String status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "read_at")
    private Instant readAt;

    protected NotificationJpaEntity() {}

    public NotificationJpaEntity(UUID id, UUID userId, String type, String subject,
                                  String messageBody, String status,
                                  Instant createdAt, Instant readAt) {
        this.id = id;
        this.userId = userId;
        this.type = type;
        this.subject = subject;
        this.messageBody = messageBody;
        this.status = status;
        this.createdAt = createdAt;
        this.readAt = readAt;
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public String getType() { return type; }
    public String getSubject() { return subject; }
    public String getMessageBody() { return messageBody; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getReadAt() { return readAt; }

    public void setStatus(String status) { this.status = status; }
    public void setReadAt(Instant readAt) { this.readAt = readAt; }
}
