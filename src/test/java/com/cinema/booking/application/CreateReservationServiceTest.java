package com.cinema.booking.application;

import com.cinema.booking.application.port.in.CreateReservationUseCase;
import com.cinema.booking.application.port.out.ClockPort;
import com.cinema.booking.application.port.out.NotificationRequestPort;
import com.cinema.booking.application.port.out.PaymentRequestPort;
import com.cinema.booking.application.port.out.ReservationRepositoryPort;
import com.cinema.booking.application.port.out.ScreeningAvailabilityPort;
import com.cinema.booking.application.service.ReservationApplicationService;
import com.cinema.booking.domain.ReservationCreated;
import com.cinema.booking.domain.SeatId;
import com.cinema.booking.domain.SeatSelection;
import com.cinema.identity.domain.UserId;
import com.cinema.schedule.domain.DiscountRule;
import com.cinema.schedule.domain.ScreeningId;
import com.cinema.schedule.domain.TicketType;
import com.cinema.shared.domain.ConflictException;
import com.cinema.shared.domain.Money;
import com.cinema.shared.domain.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for reservation creation use case.
 *
 * <p>Requirements: 8.1–8.8
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CreateReservationService")
class CreateReservationServiceTest {

    @Mock private ReservationRepositoryPort reservationRepository;
    @Mock private ScreeningAvailabilityPort screeningAvailability;
    @Mock private PaymentRequestPort paymentRequest;
    @Mock private NotificationRequestPort notificationRequest;
    @Mock private ClockPort clock;
    @Mock private ApplicationEventPublisher eventPublisher;

    private ReservationApplicationService service;

    private static final UserId USER_ID = UserId.generate();
    private static final ScreeningId SCREENING_ID = ScreeningId.generate();
    private static final SeatId SEAT_ID = SeatId.generate();
    private static final Money BASE_PRICE = new Money(new BigDecimal("25.00"));
    private static final Instant NOW = Instant.parse("2025-06-01T10:00:00Z");

    @BeforeEach
    void setUp() {
        service = new ReservationApplicationService(
            reservationRepository, screeningAvailability, paymentRequest,
            notificationRequest, clock, eventPublisher);
    }

    @Test
    @DisplayName("happy path: reservation saved, ReservationCreated published, returns result with totalPrice")
    void create_happyPath_savesReservationAndPublishesEvent() {
        when(clock.now()).thenReturn(NOW);
        when(screeningAvailability.getScreeningData(SCREENING_ID))
            .thenReturn(new ScreeningAvailabilityPort.ScreeningData(
                SCREENING_ID, BASE_PRICE, Set.of(SEAT_ID), List.of()));
        when(screeningAvailability.getOccupiedSeats(SCREENING_ID)).thenReturn(Set.of());
        when(paymentRequest.initiatePayment(any(), any(), any()))
            .thenReturn(new PaymentRequestPort.PaymentInitData("http://pay.example.com", "txn-1"));

        CreateReservationUseCase.CreateReservationCommand command =
            new CreateReservationUseCase.CreateReservationCommand(
                USER_ID, SCREENING_ID,
                List.of(new SeatSelection(SEAT_ID, TicketType.NORMAL)));

        CreateReservationUseCase.CreateReservationResult result = service.create(command);

        assertThat(result.reservationId()).isNotNull();
        assertThat(result.totalPrice()).isEqualTo(BASE_PRICE);
        assertThat(result.paymentInitData().paymentLink()).isEqualTo("http://pay.example.com");

        verify(reservationRepository).save(any());
        ArgumentCaptor<ReservationCreated> eventCaptor = ArgumentCaptor.forClass(ReservationCreated.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());
        assertThat(eventCaptor.getValue().userId()).isEqualTo(USER_ID);
    }

    @Test
    @DisplayName("occupied seat: throws ConflictException, save not called")
    void create_occupiedSeat_throwsConflictException() {
        when(screeningAvailability.getScreeningData(SCREENING_ID))
            .thenReturn(new ScreeningAvailabilityPort.ScreeningData(
                SCREENING_ID, BASE_PRICE, Set.of(SEAT_ID), List.of()));
        when(screeningAvailability.getOccupiedSeats(SCREENING_ID)).thenReturn(Set.of(SEAT_ID));

        CreateReservationUseCase.CreateReservationCommand command =
            new CreateReservationUseCase.CreateReservationCommand(
                USER_ID, SCREENING_ID,
                List.of(new SeatSelection(SEAT_ID, TicketType.NORMAL)));

        assertThatThrownBy(() -> service.create(command))
            .isInstanceOf(ConflictException.class);

        verify(reservationRepository, never()).save(any());
    }

    @Test
    @DisplayName("null userId: throws ValidationException")
    void create_nullUserId_throwsValidationException() {
        CreateReservationUseCase.CreateReservationCommand command =
            new CreateReservationUseCase.CreateReservationCommand(
                null, SCREENING_ID,
                List.of(new SeatSelection(SEAT_ID, TicketType.NORMAL)));

        assertThatThrownBy(() -> service.create(command))
            .isInstanceOf(ValidationException.class);
    }
}
