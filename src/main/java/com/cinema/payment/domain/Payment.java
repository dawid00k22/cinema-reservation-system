package com.cinema.payment.domain;

import com.cinema.booking.domain.ReservationId;
import com.cinema.identity.domain.UserId;
import com.cinema.shared.domain.Money;
import com.cinema.shared.domain.ValidationException;

import java.time.Instant;

/**
 * Payment aggregate root.
 *
 * <p>Manages the lifecycle of a payment: PENDING → ACCEPTED/REJECTED/CANCELLED,
 * and ACCEPTED → REFUNDED.
 *
 * <p>Requirements: 11.1–11.9
 */
public class Payment {

    private final PaymentId id;
    private final ReservationId reservationId;
    private final UserId userId;
    private final Money amount;
    private PaymentStatus status;
    private PaymentProviderTransactionId providerTransactionId;
    private final Instant createdAt;
    private Instant updatedAt;

    private Payment(PaymentId id, ReservationId reservationId, UserId userId,
                    Money amount, PaymentStatus status,
                    PaymentProviderTransactionId providerTransactionId,
                    Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.reservationId = reservationId;
        this.userId = userId;
        this.amount = amount;
        this.status = status;
        this.providerTransactionId = providerTransactionId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * Creates a new Payment in PENDING status.
     */
    public static Payment create(ReservationId reservationId, UserId userId, Money amount) {
        Instant now = Instant.now();
        return new Payment(
            PaymentId.generate(),
            reservationId,
            userId,
            amount,
            PaymentStatus.PENDING,
            null,
            now,
            now
        );
    }

    /**
     * Reconstructs a Payment from persistence (all fields provided).
     */
    public static Payment reconstitute(PaymentId id, ReservationId reservationId, UserId userId,
                                       Money amount, PaymentStatus status,
                                       PaymentProviderTransactionId providerTransactionId,
                                       Instant createdAt, Instant updatedAt) {
        return new Payment(id, reservationId, userId, amount, status,
            providerTransactionId, createdAt, updatedAt);
    }

    /**
     * Transitions PENDING → ACCEPTED.
     *
     * @throws ValidationException if current status is not PENDING
     */
    public void accept(PaymentProviderTransactionId providerTransactionId) {
        if (this.status != PaymentStatus.PENDING) {
            throw new ValidationException(
                "Payment can only be accepted from PENDING status, current: " + this.status);
        }
        this.providerTransactionId = providerTransactionId;
        this.status = PaymentStatus.ACCEPTED;
        this.updatedAt = Instant.now();
    }

    /**
     * Transitions PENDING → REJECTED.
     *
     * @throws ValidationException if current status is not PENDING
     */
    public void reject() {
        if (this.status != PaymentStatus.PENDING) {
            throw new ValidationException(
                "Payment can only be rejected from PENDING status, current: " + this.status);
        }
        this.status = PaymentStatus.REJECTED;
        this.updatedAt = Instant.now();
    }

    /**
     * Transitions PENDING → CANCELLED.
     *
     * @throws PaymentNotCancellableException if current status is not PENDING
     */
    public void cancel() {
        if (this.status != PaymentStatus.PENDING) {
            throw PaymentNotCancellableException.forStatus(this.status);
        }
        this.status = PaymentStatus.CANCELLED;
        this.updatedAt = Instant.now();
    }

    /**
     * Transitions ACCEPTED → REFUNDED.
     *
     * @throws ValidationException if current status is not ACCEPTED
     */
    public void refund() {
        if (this.status != PaymentStatus.ACCEPTED) {
            throw new ValidationException(
                "Payment can only be refunded from ACCEPTED status, current: " + this.status);
        }
        this.status = PaymentStatus.REFUNDED;
        this.updatedAt = Instant.now();
    }

    // -------------------------------------------------------------------------
    // Getters
    // -------------------------------------------------------------------------

    public PaymentId getId() {
        return id;
    }

    public ReservationId getReservationId() {
        return reservationId;
    }

    public UserId getUserId() {
        return userId;
    }

    public Money getAmount() {
        return amount;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public PaymentProviderTransactionId getProviderTransactionId() {
        return providerTransactionId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
