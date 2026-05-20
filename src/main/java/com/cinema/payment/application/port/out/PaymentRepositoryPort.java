package com.cinema.payment.application.port.out;

import com.cinema.booking.domain.ReservationId;
import com.cinema.payment.domain.Payment;
import com.cinema.payment.domain.PaymentId;

import java.util.Optional;

/**
 * Output port for persisting and retrieving Payment aggregates.
 *
 * <p>Requirements: 11.1–11.9
 */
public interface PaymentRepositoryPort {

    void save(Payment payment);

    Optional<Payment> findById(PaymentId id);

    Optional<Payment> findByReservationId(ReservationId reservationId);
}
