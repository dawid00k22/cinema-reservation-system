package com.cinema.shared.infrastructure.event;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for RetryableEventListener and DeadLetterStore.
 * No Spring context — pure Java.
 */
class EventDeliveryRetryTest {

    private DeadLetterStore deadLetterStore;
    private TestRetryableListener listener;

    @BeforeEach
    void setUp() {
        deadLetterStore = new DeadLetterStore();
        listener = new TestRetryableListener(deadLetterStore);
    }

    @Test
    void listenerThatFailsThreeTimesThenSucceeds_isNotStoredInDeadLetterStore() {
        // Fails on attempts 1, 2, 3 — succeeds on attempt 4 (within MAX_RETRIES=3 extra attempts)
        AtomicInteger callCount = new AtomicInteger(0);
        Object event = "test-event";

        listener.handleWithRetry(event, () -> {
            int count = callCount.incrementAndGet();
            if (count <= 3) {
                throw new RuntimeException("Simulated failure #" + count);
            }
            // 4th call succeeds
        });

        assertThat(deadLetterStore.getEntries()).isEmpty();
        assertThat(callCount.get()).isEqualTo(4);
    }

    @Test
    void listenerThatFailsFourTimes_isStoredInDeadLetterStore() {
        // Fails on all 4 attempts (initial + 3 retries) — exceeds MAX_RETRIES
        AtomicInteger callCount = new AtomicInteger(0);
        Object event = "test-event-dead";

        listener.handleWithRetry(event, () -> {
            callCount.incrementAndGet();
            throw new RuntimeException("Always fails");
        });

        assertThat(deadLetterStore.getEntries()).hasSize(1);
        assertThat(callCount.get()).isEqualTo(4); // 1 initial + 3 retries
    }

    @Test
    void deadLetterStoreEntry_preservesOriginalEventPayload() {
        Object originalEvent = new SampleEvent("payload-data", 42);

        listener.handleWithRetry(originalEvent, () -> {
            throw new RuntimeException("Failure");
        });

        assertThat(deadLetterStore.getEntries()).hasSize(1);
        DeadLetterStore.DeadLetterEntry entry = deadLetterStore.getEntries().get(0);
        assertThat(entry.event()).isSameAs(originalEvent);
        assertThat(entry.event()).isEqualTo(originalEvent);
        assertThat(entry.listenerClass()).isEqualTo(TestRetryableListener.class.getName());
        assertThat(entry.cause()).isNotNull();
        assertThat(entry.storedAt()).isNotNull();
    }

    // -------------------------------------------------------------------------
    // Test helpers
    // -------------------------------------------------------------------------

    /** Concrete subclass that exposes handleWithRetry for testing. */
    static class TestRetryableListener extends RetryableEventListener {
        TestRetryableListener(DeadLetterStore deadLetterStore) {
            super(deadLetterStore);
        }

        @Override
        public void handleWithRetry(Object event, Runnable handler) {
            super.handleWithRetry(event, handler);
        }
    }

    record SampleEvent(String payload, int value) {}
}
