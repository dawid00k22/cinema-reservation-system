package com.cinema.payment.application;

import com.cinema.booking.domain.ReservationId;
import com.cinema.identity.domain.UserId;
import com.cinema.payment.application.port.in.CreatePaymentUseCase;
import com.cinema.payment.application.port.out.NotificationRequestPort;
import com.cinema.payment.application.port.out.PaymentGatewayPort;
import com.cinema.payment.application.port.out.PaymentRepositoryPort;
import com.cinema.payment.application.service.PaymentApplicationService;
import com.cinema.payment.domain.PaymentCreated;
import com.cinema.shared.domain.InfrastructureException;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for payment creation use case.
 *
 * <p>Requirements: 11.1
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CreatePaymentService")
class CreatePaymentServiceTest {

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

    @Test
    @DisplayName("happy path: Payment saved, PaymentCreated published, returns paymentLink")
    void create_happyPath_saveAndPublishAndReturnLink() {
        ReservationId reservationId = ReservationId.generate();
        UserId userId = UserId.generate();

        when(paymentGateway.createCharge(any(), any(), any()))
            .thenReturn(new PaymentGatewayPort.PaymentGatewayResult(
                "http://pay.mock/link", "mock-txn-001"));

        CreatePaymentUseCase.CreatePaymentResult result = service.create(
            new CreatePaymentUseCase.CreatePaymentCommand(reservationId, userId, AMOUNT));

        verify(paymentRepository).save(any());
        ArgumentCaptor<PaymentCreated> captor = ArgumentCaptor.forClass(PaymentCreated.class);
        verify(eventPublisher).publishEvent(captor.capture());
        assertThat(captor.getValue().reservationId()).isEqualTo(reservationId);
        assertThat(result.paymentLink()).isEqualTo("http://pay.mock/link");
        assertThat(result.paymentId()).isNotNull();
    }

    @Test
    @DisplayName("gateway failure: throws InfrastructureException")
    void create_gatewayFailure_throwsInfrastructureException() {
        ReservationId reservationId = ReservationId.generate();
        UserId userId = UserId.generate();

        when(paymentGateway.createCharge(any(), any(), any()))
            .thenThrow(new RuntimeException("Gateway unavailable"));

        assertThatThrownBy(() -> service.create(
            new CreatePaymentUseCase.CreatePaymentCommand(reservationId, userId, AMOUNT)))
            .isInstanceOf(InfrastructureException.class);
    }
}
