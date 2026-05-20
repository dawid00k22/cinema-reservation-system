package com.cinema.booking.application;

import com.cinema.booking.application.port.in.ConfirmReservationPaymentUseCase;
import com.cinema.booking.application.port.out.ClockPort;
import com.cinema.booking.application.port.out.NotificationRequestPort;
import com.cinema.booking.application.port.out.QRCodeGeneratorPort;
import com.cinema.booking.application.port.out.ReservationRepositoryPort;
import com.cinema.booking.application.port.out.TicketRepositoryPort;
import com.cinema.booking.application.service.BookingApplicationService;
import com.cinema.booking.domain.QRCode;
import com.cinema.booking.domain.Reservation;
import com.cinema.booking.domain.ReservationStatus;
import com.cinema.booking.domain.ReservedSeat;
import com.cinema.booking.domain.SeatId;
import com.cinema.booking.domain.TicketAvailable;
import com.cinema.booking.domain.TicketGenerated;
import com.cinema.identity.domain.UserId;
import com.cinema.schedule.domain.ScreeningId;
import com.cinema.schedule.domain.TicketType;
import com.cinema.shared.domain.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for payment confirmation and ticket generation use case.
 *
 * <p>Requirements: 12.1–12.9
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ConfirmReservationPaymentService")
class ConfirmReservationPaymentServiceTest {

    @Mock private ReservationRepositoryPort reservationRepository;
    @Mock private TicketRepositoryPort ticketRepository;
    @Mock private QRCodeGeneratorPort qrCodeGenerator;
    @Mock private NotificationRequestPort notificationRequest;
    @Mock private ClockPort clock;
    @Mock private ApplicationEventPublisher eventPublisher;

    private BookingApplicationService service;

    private static final Instant NOW = Instant.parse("2025-06-01T10:00:00Z");
    private static final Clock FIXED_CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);

    @BeforeEach
    void setUp() {
        service = new BookingApplicationService(
            reservationRepository, ticketRepository, qrCodeGenerator,
            notificationRequest, clock, eventPublisher);
        when(clock.now()).thenReturn(NOW);
    }

    private Reservation buildPendingReservation() {
        SeatId seatId = SeatId.generate();
        ReservedSeat seat = new ReservedSeat(seatId, TicketType.NORMAL, new Money(new BigDecimal("25.00")));
        return Reservation.create(UserId.generate(), ScreeningId.generate(), List.of(seat),
            new Money(new BigDecimal("25.00")), FIXED_CLOCK);
    }

    @Test
    @DisplayName("payment accepted: CONFIRMED, Ticket created, QR generated, TicketGenerated + TicketAvailable published")
    void confirm_paymentAccepted_confirmsAndGeneratesTicket() {
        Reservation reservation = buildPendingReservation();
        when(reservationRepository.findById(reservation.getId()))
            .thenReturn(Optional.of(reservation));
        when(qrCodeGenerator.generate(any(), any()))
            .thenReturn(new QRCode("qr-data", "base64image"));

        service.confirm(new ConfirmReservationPaymentUseCase.ConfirmPaymentCommand(
            reservation.getId(), "payment-1", new Money(new BigDecimal("25.00"))));

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CONFIRMED);
        verify(ticketRepository).save(any());
        verify(eventPublisher).publishEvent(any(com.cinema.booking.domain.ReservationConfirmed.class));
        verify(eventPublisher).publishEvent(any(TicketGenerated.class));
        verify(eventPublisher).publishEvent(any(TicketAvailable.class));
        verify(notificationRequest).notifyTicketReady(any(), any(), any());
    }

    @Test
    @DisplayName("QR generation fails: reservation stays CONFIRMED, no ticket saved, no TicketGenerated event")
    void confirm_qrGenerationFails_reservationConfirmedButNoTicket() {
        Reservation reservation = buildPendingReservation();
        when(reservationRepository.findById(reservation.getId()))
            .thenReturn(Optional.of(reservation));
        when(qrCodeGenerator.generate(any(), any()))
            .thenThrow(new RuntimeException("QR generation failed"));

        service.confirm(new ConfirmReservationPaymentUseCase.ConfirmPaymentCommand(
            reservation.getId(), "payment-1", new Money(new BigDecimal("25.00"))));

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CONFIRMED);
        verify(ticketRepository, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any(TicketGenerated.class));
        verify(eventPublisher, never()).publishEvent(any(TicketAvailable.class));
    }
}
