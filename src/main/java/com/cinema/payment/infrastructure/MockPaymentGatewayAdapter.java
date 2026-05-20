package com.cinema.payment.infrastructure;

import com.cinema.booking.domain.ReservationId;
import com.cinema.payment.application.port.out.PaymentGatewayPort;
import com.cinema.payment.domain.PaymentProviderTransactionId;
import com.cinema.shared.domain.Money;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Mock implementation of {@link PaymentGatewayPort} for development and testing.
 * Simulates a Stripe-like payment gateway.
 *
 * <p>Requirements: 11.1, 11.8
 */
@Component
public class MockPaymentGatewayAdapter implements PaymentGatewayPort {

    @Override
    public PaymentGatewayResult createCharge(ReservationId reservationId, Money amount,
                                             String callbackUrl) {
        String paymentLink = "http://pay.mock/" + reservationId.value();
        String providerTransactionId = "mock-txn-" + UUID.randomUUID();
        return new PaymentGatewayResult(paymentLink, providerTransactionId);
    }

    @Override
    public RefundResult refund(PaymentProviderTransactionId transactionId, Money amount) {
        return new RefundResult(true, "refunded");
    }
}
