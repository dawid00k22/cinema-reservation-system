package com.cinema.payment.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * JPA entity for persisting PaymentTransaction records.
 *
 * <p>Maps to the {@code payment_transactions} table (H2 flat schema).
 */
@Entity
@Table(name = "payment_transactions", schema = "payment")
public class PaymentTransactionJpaEntity {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "payment_id", nullable = false)
    private UUID paymentId;

    @Column(name = "type", nullable = false, length = 20)
    private String type;

    @Column(name = "amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(name = "provider_response", columnDefinition = "jsonb")
    private String providerResponse;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected PaymentTransactionJpaEntity() {}

    public PaymentTransactionJpaEntity(UUID id, UUID paymentId, String type,
                                       BigDecimal amount, String providerResponse,
                                       Instant createdAt) {
        this.id = id;
        this.paymentId = paymentId;
        this.type = type;
        this.amount = amount;
        this.providerResponse = providerResponse;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public UUID getPaymentId() { return paymentId; }
    public String getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public String getProviderResponse() { return providerResponse; }
    public Instant getCreatedAt() { return createdAt; }
}
