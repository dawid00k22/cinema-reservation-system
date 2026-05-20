package com.cinema.payment.application.port.out;

import com.cinema.booking.domain.ReservationId;
import com.cinema.payment.domain.PaymentProviderTransactionId;
import com.cinema.shared.domain.Money;

/**
 * Output port for interacting with the external payment gateway.
 *
 * <p>Requirements: 11.1, 11.8, 11.9
 */
public interface PaymentGatewayPort {

    /**
     * Creates a charge at the payment gateway.
     *
     * @return result containing the payment link and provider transaction ID
     */
    PaymentGatewayResult createCharge(ReservationId reservationId, Money amount, String callbackUrl);

    /**
     * Requests a refund from the payment gateway.
     *
     * @return result indicating success or failure
     */
    RefundResult refund(PaymentProviderTransactionId transactionId, Money amount);

    record PaymentGatewayResult(String paymentLink, String providerTransactionId) {}

    record RefundResult(boolean success, String message) {}
}
