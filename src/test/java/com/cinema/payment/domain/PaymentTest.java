package com.cinema.payment.domain;

import com.cinema.booking.domain.ReservationId;
import com.cinema.identity.domain.UserId;
import com.cinema.shared.domain.Money;
import com.cinema.shared.domain.ValidationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for the {@link Payment} aggregate.
 *
 * <p>Requirements: 11.1–11.9
 */
@DisplayName("Payment")
class PaymentTest {

    private static final Money AMOUNT = new Money(new BigDecimal("50.00"));

    private Payment createPendingPayment() {
        return Payment.create(ReservationId.generate(), UserId.generate(), AMOUNT);
    }

    @Test
    @DisplayName("create() sets status=PENDING")
    void create_setsStatusPending() {
        Payment payment = createPendingPayment();

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.PENDING);
        assertThat(payment.getId()).isNotNull();
        assertThat(payment.getCreatedAt()).isNotNull();
        assertThat(payment.getUpdatedAt()).isNotNull();
        assertThat(payment.getProviderTransactionId()).isNull();
    }

    @Test
    @DisplayName("accept() on PENDING transitions to ACCEPTED")
    void accept_onPending_transitionsToAccepted() {
        Payment payment = createPendingPayment();
        PaymentProviderTransactionId txnId = new PaymentProviderTransactionId("txn-123");

        payment.accept(txnId);

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.ACCEPTED);
        assertThat(payment.getProviderTransactionId()).isEqualTo(txnId);
    }

    @Test
    @DisplayName("accept() on REJECTED throws ValidationException")
    void accept_onRejected_throwsValidationException() {
        Payment payment = createPendingPayment();
        payment.reject();

        assertThatThrownBy(() -> payment.accept(new PaymentProviderTransactionId("txn-456")))
            .isInstanceOf(ValidationException.class);
    }

    @Test
    @DisplayName("cancel() on PENDING transitions to CANCELLED")
    void cancel_onPending_transitionsToCancelled() {
        Payment payment = createPendingPayment();

        payment.cancel();

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.CANCELLED);
    }

    @Test
    @DisplayName("cancel() on ACCEPTED throws PaymentNotCancellableException")
    void cancel_onAccepted_throwsPaymentNotCancellableException() {
        Payment payment = createPendingPayment();
        payment.accept(new PaymentProviderTransactionId("txn-789"));

        assertThatThrownBy(payment::cancel)
            .isInstanceOf(PaymentNotCancellableException.class);
    }

    @Test
    @DisplayName("refund() on ACCEPTED transitions to REFUNDED")
    void refund_onAccepted_transitionsToRefunded() {
        Payment payment = createPendingPayment();
        payment.accept(new PaymentProviderTransactionId("txn-abc"));

        payment.refund();

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.REFUNDED);
    }

    @Test
    @DisplayName("refund() on PENDING throws ValidationException")
    void refund_onPending_throwsValidationException() {
        Payment payment = createPendingPayment();

        assertThatThrownBy(payment::refund)
            .isInstanceOf(ValidationException.class);
    }
}
