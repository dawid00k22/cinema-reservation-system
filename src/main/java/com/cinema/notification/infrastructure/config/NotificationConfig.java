package com.cinema.notification.infrastructure.config;

import com.cinema.notification.application.port.out.ClockPort;
import com.cinema.notification.application.port.out.InAppNotificationPort;
import com.cinema.notification.application.port.out.NotificationRepositoryPort;
import com.cinema.notification.application.service.NotificationApplicationService;
import com.cinema.notification.application.service.NotificationHistoryApplicationService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring configuration for the Notification Context.
 *
 * <p>Wires application services with their port dependencies.
 *
 * <p>Requirements: 14.1–14.4
 */
@Configuration
public class NotificationConfig {

    @Bean
    public NotificationApplicationService notificationApplicationService(
            NotificationRepositoryPort repository,
            InAppNotificationPort inAppPort,
            ClockPort clock,
            ApplicationEventPublisher eventPublisher) {
        return new NotificationApplicationService(repository, inAppPort, clock, eventPublisher);
    }

    @Bean
    public NotificationHistoryApplicationService notificationHistoryApplicationService(
            NotificationRepositoryPort repository) {
        return new NotificationHistoryApplicationService(repository);
    }
}
