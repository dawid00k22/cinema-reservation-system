package com.cinema.payment.application;

import com.cinema.booking.domain.ReservationId;
import com.cinema.identity.domain.UserId;
import com.cinema.payment.application.port.out.NotificationRequestPort;
import com.cinema.payment.application.port.out.PaymentGatewayPort;
import com.cinema.payment.application.port.out.PaymentRepositoryPort;
import com.cinema.payment.application.service.PaymentApplicationService;
import com.cinema.payment.domain.Payment;
import com.cinema.payment.domain.PaymentProviderTransactionId;
import com.cinema.payment.domain.PaymentStatus;
import com.cinema.shared.domain.InfrastructureException;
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
 * Unit tests for payment refund use case.
 *
 * <p>Requirements: 11.8, 11.9
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RefundPaymentService")
class RefundPaymentServiceTest {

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

    private Payment buildAcceptedPayment() {
        Payment payment = Payment.create(ReservationId.generate(), UserId.generate(), AMOUNT);
        payment.accept(new PaymentProviderTransactionId("txn-accepted-001"));
        return payment;
    }

    @Test
    @DisplayName("ACCEPTED + gateway success: REFUNDED, saved, notified")
    void refund_acceptedAndGatewaySuccess_refundedAndNotified() {
        Payment payment = buildAcceptedPayment();
        when(paymentRepository.findById(payment.getId()))
            .thenReturn(Optional.of(payment));
        when(paymentGateway.refund(any(), any()))
            .thenReturn(new PaymentGatewayPort.RefundResult(true, "refunded"));

        service.refund(payment.getId(), UserId.generate());

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.REFUNDED);
        verify(paymentRepository).save(payment);
        verify(notificationRequest).notifyPaymentRefunded(any(), any());
    }

    @Test
    @DisplayName("gateway failure: throws InfrastructureException, status unchanged")
    void refund_gatewayFailure_throwsInfrastructureException() {
        Payment payment = buildAcceptedPayment();
        when(paymentRepository.findById(payment.getId()))
            .thenReturn(Optional.of(payment));
        when(paymentGateway.refund(any(), any()))
            .thenReturn(new PaymentGatewayPort.RefundResult(false, "gateway error"));

        assertThatThrownBy(() -> service.refund(payment.getId(), UserId.generate()))
            .isInstanceOf(InfrastructureException.class);

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.ACCEPTED);
    }
}
