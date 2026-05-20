package com.cinema.payment.application.service;

import com.cinema.identity.domain.UserId;
import com.cinema.payment.application.port.in.CancelPaymentUseCase;
import com.cinema.payment.application.port.in.CreatePaymentUseCase;
import com.cinema.payment.application.port.in.GetPaymentStatusUseCase;
import com.cinema.payment.application.port.in.RefundPaymentUseCase;
import com.cinema.payment.application.port.out.BookingConfirmationPort;
import com.cinema.payment.application.port.out.NotificationRequestPort;
import com.cinema.payment.application.port.out.PaymentGatewayPort;
import com.cinema.payment.application.port.out.PaymentRepositoryPort;
import com.cinema.payment.domain.Payment;
import com.cinema.payment.domain.PaymentCreated;
import com.cinema.payment.domain.PaymentId;
import com.cinema.payment.domain.PaymentProviderTransactionId;
import com.cinema.payment.domain.PaymentStatus;
import com.cinema.payment.domain.RefundPolicy;
import com.cinema.shared.domain.InfrastructureException;
import com.cinema.shared.domain.NotFoundException;
import com.cinema.shared.domain.ValidationException;
import org.springframework.context.ApplicationEventPublisher;

/**
 * Application service implementing payment lifecycle use cases.
 *
 * <p>Requirements: 11.1, 11.5–11.9
 */
public class PaymentApplicationService
    implements CreatePaymentUseCase, GetPaymentStatusUseCase,
               CancelPaymentUseCase, RefundPaymentUseCase {

    private static final String CALLBACK_URL = "http://localhost:8080/api/v1/payment/callbacks/stripe";

    private final PaymentRepositoryPort paymentRepository;
    private final PaymentGatewayPort paymentGateway;
    private final NotificationRequestPort notificationRequest;
    private final RefundPolicy refundPolicy;
    private final ApplicationEventPublisher eventPublisher;

    public PaymentApplicationService(PaymentRepositoryPort paymentRepository,
                                     PaymentGatewayPort paymentGateway,
                                     NotificationRequestPort notificationRequest,
                                     ApplicationEventPublisher eventPublisher) {
        this.paymentRepository = paymentRepository;
        this.paymentGateway = paymentGateway;
        this.notificationRequest = notificationRequest;
        this.refundPolicy = new RefundPolicy();
        this.eventPublisher = eventPublisher;
    }

    @Override
    public CreatePaymentResult create(CreatePaymentCommand command) {
        Payment payment = Payment.create(command.reservationId(), command.userId(), command.amount());
        paymentRepository.save(payment);

        PaymentGatewayPort.PaymentGatewayResult gatewayResult;
        try {
            gatewayResult = paymentGateway.createCharge(
                command.reservationId(), command.amount(), CALLBACK_URL);
        } catch (Exception e) {
            throw new InfrastructureException("Payment gateway failed to create charge: " + e.getMessage(), e);
        }

        eventPublisher.publishEvent(new PaymentCreated(
            payment.getId(), payment.getReservationId(), payment.getUserId(),
            payment.getAmount(), payment.getCreatedAt()));

        return new CreatePaymentResult(payment.getId(), gatewayResult.paymentLink());
    }

    @Override
    public PaymentStatus getStatus(PaymentId paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
            .orElseThrow(() -> NotFoundException.of("Payment", paymentId.value()));
        return payment.getStatus();
    }

    @Override
    public void cancel(PaymentId paymentId, UserId requestingUserId) {
        Payment payment = paymentRepository.findById(paymentId)
            .orElseThrow(() -> NotFoundException.of("Payment", paymentId.value()));
        payment.cancel();
        paymentRepository.save(payment);
    }

    @Override
    public void refund(PaymentId paymentId, UserId requestingUserId) {
        Payment payment = paymentRepository.findById(paymentId)
            .orElseThrow(() -> NotFoundException.of("Payment", paymentId.value()));

        if (!refundPolicy.isEligibleForRefund(payment.getStatus())) {
            throw new ValidationException(
                "Payment is not eligible for refund, current status: " + payment.getStatus());
        }

        PaymentGatewayPort.RefundResult refundResult;
        try {
            refundResult = paymentGateway.refund(
                payment.getProviderTransactionId(), payment.getAmount());
        } catch (Exception e) {
            throw new InfrastructureException("Payment gateway failed to process refund: " + e.getMessage(), e);
        }

        if (!refundResult.success()) {
            throw new InfrastructureException("Refund failed: " + refundResult.message());
        }

        payment.refund();
        paymentRepository.save(payment);
        notificationRequest.notifyPaymentRefunded(payment.getUserId(), payment.getId());
    }
}
