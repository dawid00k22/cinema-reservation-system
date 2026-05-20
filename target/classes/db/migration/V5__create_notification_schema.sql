-- V5: Notification schema — notifications, notification templates
-- Bounded Context: Notification Context

CREATE SCHEMA IF NOT EXISTS notification;

CREATE TABLE notification.notifications (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id         UUID NOT NULL,
    type            VARCHAR(50) NOT NULL,
    subject         VARCHAR(255) NOT NULL,
    message_body    TEXT NOT NULL,
    status          VARCHAR(10) NOT NULL DEFAULT 'UNREAD',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    read_at         TIMESTAMPTZ
);

CREATE INDEX idx_notifications_user_created ON notification.notifications(user_id, created_at DESC);

CREATE TABLE notification.notification_templates (
    type            VARCHAR(50) PRIMARY KEY,
    subject_tpl     VARCHAR(255) NOT NULL,
    body_tpl        TEXT NOT NULL,
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);
