package com.cinema.payment.domain;

import com.cinema.shared.domain.Money;

import java.time.Instant;
import java.util.UUID;

/**
 * Entity representing a single transaction record associated with a Payment.
 * Types: CHARGE or REFUND.
 *
 * <p>Requirements: 11.8
 */
public class PaymentTransaction {

    private final UUID id;
    private final PaymentId paymentId;
    private final String type;
    private final Money amount;
    private final String providerResponse;
    private final Instant createdAt;

    public PaymentTransaction(UUID id, PaymentId paymentId, String type,
                              Money amount, String providerResponse, Instant createdAt) {
        this.id = id;
        this.paymentId = paymentId;
        this.type = type;
        this.amount = amount;
        this.providerResponse = providerResponse;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public PaymentId getPaymentId() {
        return paymentId;
    }

    public String getType() {
        return type;
    }

    public Money getAmount() {
        return amount;
    }

    public String getProviderResponse() {
        return providerResponse;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
