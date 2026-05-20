package com.cinema.payment.infrastructure.persistence;

import com.cinema.booking.domain.ReservationId;
import com.cinema.identity.domain.UserId;
import com.cinema.payment.application.port.out.PaymentRepositoryPort;
import com.cinema.payment.domain.Payment;
import com.cinema.payment.domain.PaymentId;
import com.cinema.payment.domain.PaymentProviderTransactionId;
import com.cinema.payment.domain.PaymentStatus;
import com.cinema.shared.domain.Money;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * JPA adapter implementing {@link PaymentRepositoryPort}.
 *
 * <p>Requirements: 11.1–11.9
 */
@Component
public class PaymentRepositoryAdapter implements PaymentRepositoryPort {

    private final PaymentJpaRepository jpaRepository;

    public PaymentRepositoryAdapter(PaymentJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void save(Payment payment) {
        PaymentJpaEntity entity = toEntity(payment);
        jpaRepository.save(entity);
    }

    @Override
    public Optional<Payment> findById(PaymentId id) {
        return jpaRepository.findById(id.value()).map(this::toDomain);
    }

    @Override
    public Optional<Payment> findByReservationId(ReservationId reservationId) {
        return jpaRepository.findByReservationId(reservationId.value()).map(this::toDomain);
    }

    // -------------------------------------------------------------------------
    // Mapping helpers
    // -------------------------------------------------------------------------

    private PaymentJpaEntity toEntity(Payment payment) {
        return new PaymentJpaEntity(
            payment.getId().value(),
            payment.getReservationId().value(),
            payment.getUserId().value(),
            payment.getAmount().getAmount(),
            payment.getStatus().name(),
            payment.getProviderTransactionId() != null
                ? payment.getProviderTransactionId().value() : null,
            null, // paymentLink not stored in domain aggregate
            payment.getCreatedAt(),
            payment.getUpdatedAt()
        );
    }

    private Payment toDomain(PaymentJpaEntity entity) {
        PaymentProviderTransactionId txnId = entity.getProviderTransactionId() != null
            ? new PaymentProviderTransactionId(entity.getProviderTransactionId()) : null;

        return Payment.reconstitute(
            new PaymentId(entity.getId()),
            new ReservationId(entity.getReservationId()),
            new UserId(entity.getUserId()),
            new Money(entity.getAmount()),
            PaymentStatus.valueOf(entity.getStatus()),
            txnId,
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }
}
