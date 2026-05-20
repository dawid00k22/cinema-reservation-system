package com.cinema.payment.application;

import com.cinema.booking.domain.ReservationId;
import com.cinema.identity.domain.UserId;
import com.cinema.payment.application.port.in.HandlePaymentCallbackUseCase;
import com.cinema.payment.application.port.out.BookingConfirmationPort;
import com.cinema.payment.application.port.out.NotificationRequestPort;
import com.cinema.payment.application.port.out.PaymentRepositoryPort;
import com.cinema.payment.application.service.PaymentCallbackApplicationService;
import com.cinema.payment.domain.Payment;
import com.cinema.payment.domain.PaymentAccepted;
import com.cinema.payment.domain.PaymentRejected;
import com.cinema.payment.domain.PaymentStatus;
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
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for payment callback handling use case.
 *
 * <p>Requirements: 11.2–11.4
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("HandlePaymentCallbackService")
class HandlePaymentCallbackServiceTest {

    @Mock private PaymentRepositoryPort paymentRepository;
    @Mock private BookingConfirmationPort bookingConfirmation;
    @Mock private NotificationRequestPort notificationRequest;
    @Mock private ApplicationEventPublisher eventPublisher;

    private PaymentCallbackApplicationService service;

    private static final Money AMOUNT = new Money(new BigDecimal("50.00"));

    @BeforeEach
    void setUp() {
        service = new PaymentCallbackApplicationService(
            paymentRepository, bookingConfirmation, notificationRequest, eventPublisher);
    }

    private Payment buildPendingPayment(ReservationId reservationId) {
        return Payment.create(reservationId, UserId.generate(), AMOUNT);
    }

    @Test
    @DisplayName("success callback: ACCEPTED, PaymentAccepted published, bookingConfirmation called")
    void handle_successCallback_acceptedAndConfirmed() {
        ReservationId reservationId = ReservationId.generate();
        Payment payment = buildPendingPayment(reservationId);
        when(paymentRepository.findByReservationId(reservationId))
            .thenReturn(Optional.of(payment));

        service.handle(new HandlePaymentCallbackUseCase.PaymentCallbackCommand(
            "txn-success-001", reservationId, true, AMOUNT));

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.ACCEPTED);
        verify(paymentRepository).save(payment);
        ArgumentCaptor<PaymentAccepted> captor = ArgumentCaptor.forClass(PaymentAccepted.class);
        verify(eventPublisher).publishEvent(captor.capture());
        assertThat(captor.getValue().reservationId()).isEqualTo(reservationId);
        verify(bookingConfirmation).confirmReservation(any(), any(), any());
    }

    @Test
    @DisplayName("failure callback: REJECTED, PaymentRejected published")
    void handle_failureCallback_rejected() {
        ReservationId reservationId = ReservationId.generate();
        Payment payment = buildPendingPayment(reservationId);
        when(paymentRepository.findByReservationId(reservationId))
            .thenReturn(Optional.of(payment));

        service.handle(new HandlePaymentCallbackUseCase.PaymentCallbackCommand(
            "txn-fail-001", reservationId, false, AMOUNT));

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.REJECTED);
        verify(paymentRepository).save(payment);
        ArgumentCaptor<PaymentRejected> captor = ArgumentCaptor.forClass(PaymentRejected.class);
        verify(eventPublisher).publishEvent(captor.capture());
        assertThat(captor.getValue().reservationId()).isEqualTo(reservationId);
    }

    @Test
    @DisplayName("unknown reservationId: throws NotFoundException")
    void handle_unknownReservationId_throwsNotFoundException() {
        ReservationId unknownId = ReservationId.generate();
        when(paymentRepository.findByReservationId(unknownId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.handle(
            new HandlePaymentCallbackUseCase.PaymentCallbackCommand(
                "txn-unknown", unknownId, true, AMOUNT)))
            .isInstanceOf(NotFoundException.class);
    }
}
