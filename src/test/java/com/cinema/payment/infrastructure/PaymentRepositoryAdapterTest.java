package com.cinema.payment.infrastructure;

import com.cinema.booking.domain.ReservationId;
import com.cinema.identity.domain.UserId;
import com.cinema.payment.domain.Payment;
import com.cinema.payment.domain.PaymentStatus;
import com.cinema.payment.infrastructure.persistence.PaymentRepositoryAdapter;
import com.cinema.shared.domain.Money;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for {@link PaymentRepositoryAdapter} using H2 in-memory database.
 *
 * <p>Requirements: 11.1–11.9
 */
@DataJpaTest
@ActiveProfiles("test")
@Import(PaymentRepositoryAdapter.class)
@DisplayName("PaymentRepositoryAdapter")
class PaymentRepositoryAdapterTest {

    @Autowired
    private PaymentRepositoryAdapter repository;

    private static final Money AMOUNT = new Money(new BigDecimal("50.00"));

    private Payment buildPendingPayment(ReservationId reservationId) {
        return Payment.create(reservationId, UserId.generate(), AMOUNT);
    }

    @Test
    @DisplayName("save() then findById() returns the same payment")
    void saveAndFindById_returnsSamePayment() {
        ReservationId reservationId = ReservationId.generate();
        Payment payment = buildPendingPayment(reservationId);

        repository.save(payment);
        Optional<Payment> found = repository.findById(payment.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(payment.getId());
        assertThat(found.get().getStatus()).isEqualTo(PaymentStatus.PENDING);
        assertThat(found.get().getReservationId()).isEqualTo(reservationId);
        assertThat(found.get().getAmount()).isEqualTo(AMOUNT);
    }

    @Test
    @DisplayName("findByReservationId() returns payment for that reservation")
    void findByReservationId_returnsPaymentForReservation() {
        ReservationId reservationId = ReservationId.generate();
        Payment payment = buildPendingPayment(reservationId);
        repository.save(payment);

        Optional<Payment> found = repository.findByReservationId(reservationId);

        assertThat(found).isPresent();
        assertThat(found.get().getReservationId()).isEqualTo(reservationId);
        assertThat(found.get().getId()).isEqualTo(payment.getId());
    }

    @Test
    @DisplayName("findByReservationId() returns empty for unknown reservation")
    void findByReservationId_unknownReservation_returnsEmpty() {
        Optional<Payment> found = repository.findByReservationId(ReservationId.generate());
        assertThat(found).isEmpty();
    }
}
