package com.cinema.payment.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Spring Data JPA repository for {@link PaymentTransactionJpaEntity}.
 */
public interface PaymentTransactionJpaRepository extends JpaRepository<PaymentTransactionJpaEntity, UUID> {

    List<PaymentTransactionJpaEntity> findByPaymentId(UUID paymentId);
}
