package com.cinema.booking.infrastructure.config;

import com.cinema.booking.application.port.out.ClockPort;
import com.cinema.booking.application.port.out.NotificationRequestPort;
import com.cinema.booking.application.port.out.PaymentRequestPort;
import com.cinema.booking.application.port.out.QRCodeGeneratorPort;
import com.cinema.booking.application.port.out.ReservationRepositoryPort;
import com.cinema.booking.application.port.out.ScreeningAvailabilityPort;
import com.cinema.booking.application.port.out.TicketRepositoryPort;
import com.cinema.booking.application.service.BookingApplicationService;
import com.cinema.booking.application.service.ReservationApplicationService;
import com.cinema.booking.application.service.TicketApplicationService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring configuration for the Booking Context.
 *
 * <p>Wires all application services with their port dependencies.
 *
 * <p>Requirements: 8.1–8.8, 9.1–9.4, 10.1–10.6, 12.1–12.9
 */
@Configuration
public class BookingConfig {

    @Bean
    public ReservationApplicationService reservationApplicationService(
            ReservationRepositoryPort reservationRepository,
            ScreeningAvailabilityPort screeningAvailability,
            PaymentRequestPort paymentRequest,
            NotificationRequestPort notificationRequest,
            ClockPort clock,
            ApplicationEventPublisher eventPublisher) {
        return new ReservationApplicationService(
            reservationRepository, screeningAvailability, paymentRequest,
            notificationRequest, clock, eventPublisher);
    }

    @Bean
    public BookingApplicationService bookingApplicationService(
            ReservationRepositoryPort reservationRepository,
            TicketRepositoryPort ticketRepository,
            QRCodeGeneratorPort qrCodeGenerator,
            NotificationRequestPort notificationRequest,
            ClockPort clock,
            ApplicationEventPublisher eventPublisher) {
        return new BookingApplicationService(
            reservationRepository, ticketRepository, qrCodeGenerator,
            notificationRequest, clock, eventPublisher);
    }

    @Bean
    public TicketApplicationService ticketApplicationService(
            TicketRepositoryPort ticketRepository) {
        return new TicketApplicationService(ticketRepository);
    }
}
