package com.cinema.booking.application;

import com.cinema.booking.application.port.in.CancelReservationUseCase;
import com.cinema.booking.application.port.out.ClockPort;
import com.cinema.booking.application.port.out.NotificationRequestPort;
import com.cinema.booking.application.port.out.PaymentRequestPort;
import com.cinema.booking.application.port.out.ReservationRepositoryPort;
import com.cinema.booking.application.port.out.ScreeningAvailabilityPort;
import com.cinema.booking.application.service.ReservationApplicationService;
import com.cinema.booking.domain.Reservation;
import com.cinema.booking.domain.ReservationCancelled;
import com.cinema.booking.domain.ReservationId;
import com.cinema.booking.domain.ReservationNotCancellableException;
import com.cinema.booking.domain.ReservedSeat;
import com.cinema.booking.domain.SeatId;
import com.cinema.identity.domain.UserId;
import com.cinema.schedule.domain.ScreeningId;
import com.cinema.schedule.domain.TicketType;
import com.cinema.shared.domain.AuthorizationException;
import com.cinema.shared.domain.Money;
import com.cinema.shared.domain.NotFoundException;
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
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for reservation cancellation use case.
 *
 * <p>Requirements: 10.1–10.6
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CancelReservationService")
class CancelReservationServiceTest {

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
    }

    private Reservation buildPendingReservation(UserId userId) {
        SeatId seatId = SeatId.generate();
        ReservedSeat seat = new ReservedSeat(seatId, TicketType.NORMAL, new Money(new BigDecimal("25.00")));
        return Reservation.create(userId, ScreeningId.generate(), List.of(seat),
            new Money(new BigDecimal("25.00")), FIXED_CLOCK);
    }

    @Test
    @DisplayName("PENDING reservation, correct owner: CANCELLED, ReservationCancelled published")
    void cancel_pendingOwnReservation_cancelledAndEventPublished() {
        when(clock.now()).thenReturn(NOW);
        UserId userId = UserId.generate();
        Reservation reservation = buildPendingReservation(userId);
        when(reservationRepository.findById(reservation.getId()))
            .thenReturn(Optional.of(reservation));

        service.cancel(new CancelReservationUseCase.CancelReservationCommand(
            reservation.getId(), userId));

        verify(reservationRepository).save(reservation);
        ArgumentCaptor<ReservationCancelled> captor = ArgumentCaptor.forClass(ReservationCancelled.class);
        verify(eventPublisher).publishEvent(captor.capture());
        assertThat(captor.getValue().reservationId()).isEqualTo(reservation.getId());
    }

    @Test
    @DisplayName("wrong owner: throws AuthorizationException, save not called")
    void cancel_wrongOwner_throwsAuthorizationException() {
        UserId owner = UserId.generate();
        UserId other = UserId.generate();
        Reservation reservation = buildPendingReservation(owner);
        when(reservationRepository.findById(reservation.getId()))
            .thenReturn(Optional.of(reservation));

        assertThatThrownBy(() -> service.cancel(
            new CancelReservationUseCase.CancelReservationCommand(reservation.getId(), other)))
            .isInstanceOf(AuthorizationException.class);

        verify(reservationRepository, never()).save(any());
    }

    @Test
    @DisplayName("CONFIRMED reservation: throws ReservationNotCancellableException")
    void cancel_confirmedReservation_throwsReservationNotCancellableException() {
        UserId userId = UserId.generate();
        Reservation reservation = buildPendingReservation(userId);
        reservation.confirm();
        when(reservationRepository.findById(reservation.getId()))
            .thenReturn(Optional.of(reservation));

        assertThatThrownBy(() -> service.cancel(
            new CancelReservationUseCase.CancelReservationCommand(reservation.getId(), userId)))
            .isInstanceOf(ReservationNotCancellableException.class);
    }

    @Test
    @DisplayName("not found: throws NotFoundException")
    void cancel_notFound_throwsNotFoundException() {
        ReservationId unknownId = ReservationId.generate();
        when(reservationRepository.findById(unknownId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.cancel(
            new CancelReservationUseCase.CancelReservationCommand(unknownId, UserId.generate())))
            .isInstanceOf(NotFoundException.class);
    }
}
