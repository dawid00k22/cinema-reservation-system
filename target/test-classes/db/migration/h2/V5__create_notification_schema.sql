-- V5: Notification schema (H2-compatible with schema support)
CREATE SCHEMA IF NOT EXISTS notification;

CREATE TABLE notification.notifications (
    id              UUID DEFAULT RANDOM_UUID() PRIMARY KEY,
    user_id         UUID NOT NULL,
    type            VARCHAR(50) NOT NULL,
    subject         VARCHAR(255) NOT NULL,
    message_body    CLOB NOT NULL,
    status          VARCHAR(10) NOT NULL DEFAULT 'UNREAD',
    created_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    read_at         TIMESTAMP
);

CREATE INDEX idx_notifications_user_created ON notification.notifications(user_id, created_at DESC);

CREATE TABLE notification.notification_templates (
    type            VARCHAR(50) PRIMARY KEY,
    subject_tpl     VARCHAR(255) NOT NULL,
    body_tpl        CLOB NOT NULL,
    updated_at      TIMESTAMP NOT NULL DEFAULT NOW()
);
