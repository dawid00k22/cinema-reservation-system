package com.cinema.booking.infrastructure;

import com.cinema.booking.application.port.out.PaymentRequestPort;
import com.cinema.booking.domain.ReservationId;
import com.cinema.identity.domain.UserId;
import com.cinema.shared.domain.Money;
import org.springframework.stereotype.Component;

/**
 * Stub adapter for PaymentRequestPort.
 * Returns a fixed payment link and transaction ID for testing purposes.
 *
 * <p>Requirements: 11.1
 */
@Component
public class PaymentRequestAdapter implements PaymentRequestPort {

    @Override
    public PaymentInitData initiatePayment(ReservationId reservationId, UserId userId, Money amount) {
        return new PaymentInitData("http://pay.example.com/test", "txn-stub");
    }
}
