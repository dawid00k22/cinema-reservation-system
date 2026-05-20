package com.cinema.payment.infrastructure.config;

import com.cinema.payment.application.port.out.BookingConfirmationPort;
import com.cinema.payment.application.port.out.NotificationRequestPort;
import com.cinema.payment.application.port.out.PaymentGatewayPort;
import com.cinema.payment.application.port.out.PaymentRepositoryPort;
import com.cinema.payment.application.service.PaymentApplicationService;
import com.cinema.payment.application.service.PaymentCallbackApplicationService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring configuration for the Payment Context.
 *
 * <p>Wires all application services with their port dependencies.
 *
 * <p>Requirements: 11.1–11.9
 */
@Configuration
public class PaymentConfig {

    @Bean
    public PaymentApplicationService paymentApplicationService(
            PaymentRepositoryPort paymentRepository,
            PaymentGatewayPort paymentGateway,
            NotificationRequestPort notificationRequest,
            ApplicationEventPublisher eventPublisher) {
        return new PaymentApplicationService(
            paymentRepository, paymentGateway, notificationRequest, eventPublisher);
    }

    @Bean
    public PaymentCallbackApplicationService paymentCallbackApplicationService(
            PaymentRepositoryPort paymentRepository,
            BookingConfirmationPort bookingConfirmation,
            NotificationRequestPort notificationRequest,
            ApplicationEventPublisher eventPublisher) {
        return new PaymentCallbackApplicationService(
            paymentRepository, bookingConfirmation, notificationRequest, eventPublisher);
    }
}
