package com.cinema.booking.domain;

import com.cinema.identity.domain.UserId;
import com.cinema.schedule.domain.ScreeningId;
import com.cinema.schedule.domain.TicketType;
import com.cinema.shared.domain.Money;
import com.cinema.shared.domain.ValidationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for the {@link Reservation} aggregate.
 *
 * <p>Requirements: 8.3, 8.4, 9.2, 10.1, 10.3
 */
@DisplayName("Reservation")
class ReservationTest {

    private static final Instant FIXED_NOW = Instant.parse("2025-06-01T10:00:00Z");
    private static final Clock FIXED_CLOCK = Clock.fixed(FIXED_NOW, ZoneOffset.UTC);

    private Reservation createPendingReservation() {
        UserId userId = UserId.generate();
        ScreeningId screeningId = ScreeningId.generate();
        SeatId seatId = SeatId.generate();
        ReservedSeat seat = new ReservedSeat(seatId, TicketType.NORMAL, new Money(new BigDecimal("25.00")));
        Money totalPrice = new Money(new BigDecimal("25.00"));
        return Reservation.create(userId, screeningId, List.of(seat), totalPrice, FIXED_CLOCK);
    }

    @Test
    @DisplayName("create() sets status=PENDING and expiresAt = createdAt + 15 min exactly")
    void create_setsPendingStatusAndCorrectExpiresAt() {
        Reservation reservation = createPendingReservation();

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.PENDING);
        assertThat(reservation.getCreatedAt()).isEqualTo(FIXED_NOW);
        assertThat(reservation.getExpiresAt()).isEqualTo(FIXED_NOW.plusSeconds(15 * 60));
    }

    @Test
    @DisplayName("confirm() on PENDING transitions to CONFIRMED")
    void confirm_onPending_transitionsToConfirmed() {
        Reservation reservation = createPendingReservation();

        reservation.confirm();

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CONFIRMED);
    }

    @Test
    @DisplayName("confirm() on CANCELLED throws ValidationException")
    void confirm_onCancelled_throwsValidationException() {
        Reservation reservation = createPendingReservation();
        reservation.cancel();

        assertThatThrownBy(reservation::confirm)
            .isInstanceOf(ValidationException.class);
    }

    @Test
    @DisplayName("cancel() on PENDING transitions to CANCELLED")
    void cancel_onPending_transitionsToCancelled() {
        Reservation reservation = createPendingReservation();

        reservation.cancel();

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
    }

    @Test
    @DisplayName("cancel() on CONFIRMED throws ReservationNotCancellableException")
    void cancel_onConfirmed_throwsReservationNotCancellableException() {
        Reservation reservation = createPendingReservation();
        reservation.confirm();

        assertThatThrownBy(reservation::cancel)
            .isInstanceOf(ReservationNotCancellableException.class);
    }

    @Test
    @DisplayName("expire() on PENDING transitions to EXPIRED")
    void expire_onPending_transitionsToExpired() {
        Reservation reservation = createPendingReservation();

        reservation.expire();

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.EXPIRED);
    }

    @Test
    @DisplayName("isExpired() returns true when now is after expiresAt")
    void isExpired_returnsTrue_whenNowIsAfterExpiresAt() {
        Reservation reservation = createPendingReservation();
        Instant afterExpiry = reservation.getExpiresAt().plusSeconds(1);

        assertThat(reservation.isExpired(afterExpiry)).isTrue();
    }

    @Test
    @DisplayName("isExpired() returns false when now is before expiresAt")
    void isExpired_returnsFalse_whenNowIsBeforeExpiresAt() {
        Reservation reservation = createPendingReservation();
        Instant beforeExpiry = reservation.getExpiresAt().minusSeconds(1);

        assertThat(reservation.isExpired(beforeExpiry)).isFalse();
    }
}
