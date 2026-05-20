package com.cinema.booking.application;

import com.cinema.booking.application.port.out.ClockPort;
import com.cinema.booking.application.port.out.NotificationRequestPort;
import com.cinema.booking.application.port.out.PaymentRequestPort;
import com.cinema.booking.application.port.out.ReservationRepositoryPort;
import com.cinema.booking.application.port.out.ScreeningAvailabilityPort;
import com.cinema.booking.application.service.ReservationApplicationService;
import com.cinema.booking.domain.Reservation;
import com.cinema.booking.domain.ReservationExpired;
import com.cinema.booking.domain.ReservationStatus;
import com.cinema.booking.domain.ReservedSeat;
import com.cinema.booking.domain.SeatId;
import com.cinema.identity.domain.UserId;
import com.cinema.schedule.domain.ScreeningId;
import com.cinema.schedule.domain.TicketType;
import com.cinema.shared.domain.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for reservation expiration use case.
 *
 * <p>Requirements: 9.1–9.4
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ExpireReservationsService")
class ExpireReservationsServiceTest {

    @Mock private ReservationRepositoryPort reservationRepository;
    @Mock private ScreeningAvailabilityPort screeningAvailability;
    @Mock private PaymentRequestPort paymentRequest;
    @Mock private NotificationRequestPort notificationRequest;
    @Mock private ClockPort clock;
    @Mock private ApplicationEventPublisher eventPublisher;

    private ReservationApplicationService service;

    private static final Instant NOW = Instant.parse("2025-06-01T10:00:00Z");
    private static final Clock FIXED_CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);

    @BeforeEach
    void setUp() {
        service = new ReservationApplicationService(
            reservationRepository, screeningAvailability, paymentRequest,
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
    @DisplayName("expired PENDING reservations: EXPIRED, ReservationExpired published")
    void expireOverdue_expiredPendingReservations_expiredAndEventPublished() {
        Reservation reservation = buildPendingReservation();
        when(reservationRepository.findExpiredPending(NOW)).thenReturn(List.of(reservation));

        service.expireOverdue();

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.EXPIRED);
        verify(reservationRepository).save(reservation);
        ArgumentCaptor<ReservationExpired> captor = ArgumentCaptor.forClass(ReservationExpired.class);
        verify(eventPublisher).publishEvent(captor.capture());
        assertThat(captor.getValue().reservationId()).isEqualTo(reservation.getId());
    }

    @Test
    @DisplayName("no expired reservations: nothing saved, no events")
    void expireOverdue_noExpiredReservations_nothingHappens() {
        when(reservationRepository.findExpiredPending(NOW)).thenReturn(List.of());

        service.expireOverdue();

        verify(reservationRepository, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any());
    }
}
