package com.cinema.payment.application.service;

import com.cinema.payment.application.port.in.HandlePaymentCallbackUseCase;
import com.cinema.payment.application.port.out.BookingConfirmationPort;
import com.cinema.payment.application.port.out.NotificationRequestPort;
import com.cinema.payment.application.port.out.PaymentRepositoryPort;
import com.cinema.payment.domain.Payment;
import com.cinema.payment.domain.PaymentAccepted;
import com.cinema.payment.domain.PaymentProviderTransactionId;
import com.cinema.payment.domain.PaymentRejected;
import com.cinema.payment.domain.PaymentVerificationPolicy;
import com.cinema.shared.domain.NotFoundException;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Instant;

/**
 * Application service handling payment gateway callbacks.
 *
 * <p>Requirements: 11.2–11.4
 */
public class PaymentCallbackApplicationService implements HandlePaymentCallbackUseCase {

    private final PaymentRepositoryPort paymentRepository;
    private final BookingConfirmationPort bookingConfirmation;
    private final NotificationRequestPort notificationRequest;
    private final PaymentVerificationPolicy verificationPolicy;
    private final ApplicationEventPublisher eventPublisher;

    public PaymentCallbackApplicationService(PaymentRepositoryPort paymentRepository,
                                             BookingConfirmationPort bookingConfirmation,
                                             NotificationRequestPort notificationRequest,
                                             ApplicationEventPublisher eventPublisher) {
        this.paymentRepository = paymentRepository;
        this.bookingConfirmation = bookingConfirmation;
        this.notificationRequest = notificationRequest;
        this.verificationPolicy = new PaymentVerificationPolicy();
        this.eventPublisher = eventPublisher;
    }

    @Override
    public void handle(PaymentCallbackCommand command) {
        Payment payment = paymentRepository.findByReservationId(command.reservationId())
            .orElseThrow(() -> NotFoundException.of("Payment", command.reservationId().value()));

        // Verify the callback reservation ID matches
        if (!verificationPolicy.isValidCallback(payment.getReservationId(), command.reservationId())) {
            throw NotFoundException.of("Payment for reservation", command.reservationId().value());
        }

        if (command.success()) {
            PaymentProviderTransactionId txnId =
                new PaymentProviderTransactionId(command.providerTransactionId());
            payment.accept(txnId);
            paymentRepository.save(payment);

            eventPublisher.publishEvent(new PaymentAccepted(
                payment.getId(), payment.getReservationId(), payment.getUserId(),
                payment.getAmount(), Instant.now()));

            bookingConfirmation.confirmReservation(
                payment.getReservationId(), payment.getId(), payment.getAmount());

            notificationRequest.notifyPaymentAccepted(
                payment.getUserId(), payment.getId(), payment.getReservationId());
        } else {
            payment.reject();
            paymentRepository.save(payment);

            eventPublisher.publishEvent(new PaymentRejected(
                payment.getId(), payment.getReservationId(), payment.getUserId(), Instant.now()));

            notificationRequest.notifyPaymentRejected(
                payment.getUserId(), payment.getId(), payment.getReservationId());
        }
    }
}
