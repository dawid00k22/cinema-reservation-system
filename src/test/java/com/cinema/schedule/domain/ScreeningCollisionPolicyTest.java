package com.cinema.schedule.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for ScreeningCollisionPolicy domain service.
 *
 * <p>Requirements: 5.2, 5.3
 */
@DisplayName("ScreeningCollisionPolicy")
class ScreeningCollisionPolicyTest {

    private final ScreeningCollisionPolicy policy = new ScreeningCollisionPolicy();

    private static final Instant T0 = Instant.parse("2025-01-01T10:00:00Z");
    private static final Instant T1 = Instant.parse("2025-01-01T12:00:00Z");
    private static final Instant T2 = Instant.parse("2025-01-01T14:00:00Z");
    private static final Instant T3 = Instant.parse("2025-01-01T16:00:00Z");

    @Test
    @DisplayName("Non-overlapping screenings → no collision")
    void nonOverlapping_noCollision() {
        // Existing: 10:00–12:00, New: 14:00–16:00
        ScreeningTime existing = new ScreeningTime(T0, T1);
        ScreeningTime newTime = new ScreeningTime(T2, T3);

        assertThat(policy.hasCollision(newTime, List.of(existing))).isFalse();
    }

    @Test
    @DisplayName("Overlapping screenings → collision")
    void overlapping_collision() {
        // Existing: 10:00–14:00, New: 12:00–16:00 (overlap 12:00–14:00)
        ScreeningTime existing = new ScreeningTime(T0, T2);
        ScreeningTime newTime = new ScreeningTime(T1, T3);

        assertThat(policy.hasCollision(newTime, List.of(existing))).isTrue();
    }

    @Test
    @DisplayName("Adjacent screenings (A ends exactly when B starts) → no collision")
    void adjacent_noCollision() {
        // Existing: 10:00–12:00, New: 12:00–14:00 (adjacent, no overlap)
        ScreeningTime existing = new ScreeningTime(T0, T1);
        ScreeningTime newTime = new ScreeningTime(T1, T2);

        assertThat(policy.hasCollision(newTime, List.of(existing))).isFalse();
    }

    @Test
    @DisplayName("Same time interval → collision")
    void sameTime_collision() {
        ScreeningTime existing = new ScreeningTime(T0, T2);
        ScreeningTime newTime = new ScreeningTime(T0, T2);

        assertThat(policy.hasCollision(newTime, List.of(existing))).isTrue();
    }

    @Test
    @DisplayName("Empty existing list → no collision")
    void emptyList_noCollision() {
        ScreeningTime newTime = new ScreeningTime(T0, T2);

        assertThat(policy.hasCollision(newTime, List.of())).isFalse();
    }
}
