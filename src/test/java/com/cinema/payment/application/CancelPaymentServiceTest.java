package com.cinema.payment.application;

import com.cinema.booking.domain.ReservationId;
import com.cinema.identity.domain.UserId;
import com.cinema.payment.application.port.out.NotificationRequestPort;
import com.cinema.payment.application.port.out.PaymentGatewayPort;
import com.cinema.payment.application.port.out.PaymentRepositoryPort;
import com.cinema.payment.application.service.PaymentApplicationService;
import com.cinema.payment.domain.Payment;
import com.cinema.payment.domain.PaymentNotCancellableException;
import com.cinema.payment.domain.PaymentProviderTransactionId;
import com.cinema.payment.domain.PaymentStatus;
import com.cinema.shared.domain.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
 * Unit tests for payment cancellation use case.
 *
 * <p>Requirements: 11.6, 11.7
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CancelPaymentService")
class CancelPaymentServiceTest {

    @Mock private PaymentRepositoryPort paymentRepository;
    @Mock private PaymentGatewayPort paymentGateway;
    @Mock private NotificationRequestPort notificationRequest;
    @Mock private ApplicationEventPublisher eventPublisher;

    private PaymentApplicationService service;

    private static final Money AMOUNT = new Money(new BigDecimal("50.00"));

    @BeforeEach
    void setUp() {
        service = new PaymentApplicationService(
            paymentRepository, paymentGateway, notificationRequest, eventPublisher);
    }

    private Payment buildPendingPayment() {
        return Payment.create(ReservationId.generate(), UserId.generate(), AMOUNT);
    }

    @Test
    @DisplayName("PENDING payment: transitions to CANCELLED and saved")
    void cancel_pendingPayment_cancelledAndSaved() {
        Payment payment = buildPendingPayment();
        when(paymentRepository.findById(payment.getId()))
            .thenReturn(Optional.of(payment));

        service.cancel(payment.getId(), UserId.generate());

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.CANCELLED);
        verify(paymentRepository).save(payment);
    }

    @Test
    @DisplayName("non-PENDING payment: throws PaymentNotCancellableException")
    void cancel_nonPendingPayment_throwsPaymentNotCancellableException() {
        Payment payment = buildPendingPayment();
        payment.accept(new PaymentProviderTransactionId("txn-001"));
        when(paymentRepository.findById(payment.getId()))
            .thenReturn(Optional.of(payment));

        assertThatThrownBy(() -> service.cancel(payment.getId(), UserId.generate()))
            .isInstanceOf(PaymentNotCancellableException.class);
    }
}
