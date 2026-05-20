package com.cinema.booking.domain;

import com.cinema.identity.domain.UserId;
import com.cinema.schedule.domain.ScreeningId;
import com.cinema.schedule.domain.TicketType;
import com.cinema.shared.domain.Money;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link ReservationExpirationPolicy}.
 *
 * <p>Requirements: 8.4, 9.1
 */
@DisplayName("ReservationExpirationPolicy")
class ReservationExpirationPolicyTest {

    private static final Instant FIXED_NOW = Instant.parse("2025-06-01T10:00:00Z");
    private static final Clock FIXED_CLOCK = Clock.fixed(FIXED_NOW, ZoneOffset.UTC);

    private final ReservationExpirationPolicy policy = new ReservationExpirationPolicy();

    private Reservation createReservation() {
        UserId userId = UserId.generate();
        ScreeningId screeningId = ScreeningId.generate();
        SeatId seatId = SeatId.generate();
        ReservedSeat seat = new ReservedSeat(seatId, TicketType.NORMAL, new Money(new BigDecimal("25.00")));
        return Reservation.create(userId, screeningId, List.of(seat),
            new Money(new BigDecimal("25.00")), FIXED_CLOCK);
    }

    @Test
    @DisplayName("isExpired() returns true when now is after expiresAt")
    void isExpired_returnsTrue_whenNowIsAfterExpiresAt() {
        Reservation reservation = createReservation();
        Instant afterExpiry = reservation.getExpiresAt().plusSeconds(1);

        assertThat(policy.isExpired(reservation, afterExpiry)).isTrue();
    }

    @Test
    @DisplayName("isExpired() returns false when now is before expiresAt")
    void isExpired_returnsFalse_whenNowIsBeforeExpiresAt() {
        Reservation reservation = createReservation();
        Instant beforeExpiry = reservation.getExpiresAt().minusSeconds(1);

        assertThat(policy.isExpired(reservation, beforeExpiry)).isFalse();
    }
}
