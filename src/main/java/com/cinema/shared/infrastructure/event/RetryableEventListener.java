package com.cinema.shared.infrastructure.event;

/**
 * Abstract base class for event listeners with automatic retry logic.
 *
 * <p>On failure, the handler is retried up to {@code MAX_RETRIES} additional times.
 * If all attempts are exhausted, the event is stored in the {@link DeadLetterStore}.
 */
public abstract class RetryableEventListener {

    private static final int MAX_RETRIES = 3;

    private final DeadLetterStore deadLetterStore;

    protected RetryableEventListener(DeadLetterStore deadLetterStore) {
        this.deadLetterStore = deadLetterStore;
    }

    /**
     * Executes {@code handler} with up to {@code MAX_RETRIES} retry attempts.
     * If all attempts fail, the event is stored in the dead-letter store.
     *
     * @param event   the original domain event (used for dead-letter storage)
     * @param handler the processing logic to execute
     */
    protected void handleWithRetry(Object event, Runnable handler) {
        int attempts = 0;
        Exception lastException = null;

        while (attempts <= MAX_RETRIES) {
            try {
                handler.run();
                return; // success — exit immediately
            } catch (Exception e) {
                lastException = e;
                attempts++;
            }
        }

        // All retries exhausted — store in dead-letter
        deadLetterStore.store(event, getClass().getName(), lastException);
    }
}
