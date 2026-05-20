package com.cinema.shared.infrastructure.event;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * In-memory dead-letter store for events that could not be delivered after all retries.
 *
 * <p>Production deployments should replace this with a persistent store (e.g., a DB table).
 */
@Component
public class DeadLetterStore {

    private final List<DeadLetterEntry> entries = new CopyOnWriteArrayList<>();

    public void store(Object event, String listenerClass, Throwable cause) {
        entries.add(new DeadLetterEntry(event, listenerClass, cause, Instant.now()));
    }

    public List<DeadLetterEntry> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    public record DeadLetterEntry(Object event, String listenerClass, Throwable cause, Instant storedAt) {}
}
