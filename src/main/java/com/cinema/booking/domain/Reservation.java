package com.cinema.booking.domain;

import com.cinema.identity.domain.UserId;
import com.cinema.schedule.domain.ScreeningId;
import com.cinema.shared.domain.Money;
import com.cinema.shared.domain.ValidationException;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Aggregate root representing a seat reservation.
 *
 * <p>Requirements: 8.1–8.8, 9.1–9.4, 10.1–10.6
 */
public class Reservation {

    private static final Duration EXPIRATION_DURATION = Duration.ofMinutes(15);

    private final ReservationId id;
    private final UserId userId;
    private final ScreeningId screeningId;
    private final List<ReservedSeat> seats;
    private ReservationStatus status;
    private final Money totalPrice;
    private final Instant createdAt;
    private final Instant expiresAt;

    private Reservation(ReservationId id, UserId userId, ScreeningId screeningId,
                        List<ReservedSeat> seats, ReservationStatus status,
                        Money totalPrice, Instant createdAt, Instant expiresAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.userId = Objects.requireNonNull(userId, "userId must not be null");
        this.screeningId = Objects.requireNonNull(screeningId, "screeningId must not be null");
        this.seats = List.copyOf(Objects.requireNonNull(seats, "seats must not be null"));
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.totalPrice = Objects.requireNonNull(totalPrice, "totalPrice must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.expiresAt = Objects.requireNonNull(expiresAt, "expiresAt must not be null");
    }

    /**
     * Factory method creating a new Reservation with PENDING status.
     * expiresAt = createdAt + 15 minutes.
     */
    public static Reservation create(UserId userId, ScreeningId screeningId,
                                     List<ReservedSeat> seats, Money totalPrice, Clock clock) {
        Objects.requireNonNull(userId, "userId must not be null");
        Objects.requireNonNull(screeningId, "screeningId must not be null");
        Objects.requireNonNull(seats, "seats must not be null");
        Objects.requireNonNull(totalPrice, "totalPrice must not be null");
        Objects.requireNonNull(clock, "clock must not be null");

        Instant now = clock.instant();
        Instant expiresAt = now.plus(EXPIRATION_DURATION);

        return new Reservation(
            ReservationId.generate(),
            userId,
            screeningId,
            seats,
            ReservationStatus.PENDING,
            totalPrice,
            now,
            expiresAt
        );
    }

    /**
     * Reconstitutes a Reservation from persisted state.
     */
    public static Reservation reconstitute(ReservationId id, UserId userId, ScreeningId screeningId,
                                           List<ReservedSeat> seats, ReservationStatus status,
                                           Money totalPrice, Instant createdAt, Instant expiresAt) {
        return new Reservation(id, userId, screeningId, seats, status, totalPrice, createdAt, expiresAt);
    }

    /**
     * Transitions status from PENDING to CONFIRMED.
     *
     * @throws ValidationException if status is not PENDING
     */
    public void confirm() {
        if (status != ReservationStatus.PENDING) {
            throw new ValidationException(
                "Reservation can only be confirmed when PENDING, current status: " + status);
        }
        this.status = ReservationStatus.CONFIRMED;
    }

    /**
     * Transitions status from PENDING to CANCELLED.
     *
     * @throws ReservationNotCancellableException if status is not PENDING
     */
    public void cancel() {
        if (status != ReservationStatus.PENDING) {
            throw ReservationNotCancellableException.forStatus(status);
        }
        this.status = ReservationStatus.CANCELLED;
    }

    /**
     * Transitions status from PENDING to EXPIRED. Idempotent — no-op if not PENDING.
     */
    public void expire() {
        if (status == ReservationStatus.PENDING) {
            this.status = ReservationStatus.EXPIRED;
        }
    }

    /**
     * Returns true if the reservation has passed its expiration time.
     */
    public boolean isExpired(Instant now) {
        return now.isAfter(expiresAt);
    }

    public ReservationId getId() {
        return id;
    }

    public UserId getUserId() {
        return userId;
    }

    public ScreeningId getScreeningId() {
        return screeningId;
    }

    public List<ReservedSeat> getSeats() {
        return seats;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public Money getTotalPrice() {
        return totalPrice;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }
}
