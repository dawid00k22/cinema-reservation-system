package com.cinema.shared.infrastructure;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * Infrastructure adapter that wraps Spring's {@link ApplicationEventPublisher}.
 * Used by application services to publish domain events without depending on
 * Spring infrastructure directly.
 */
@Component
public class SpringEventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;

    public SpringEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = Objects.requireNonNull(
            applicationEventPublisher, "applicationEventPublisher must not be null");
    }

    /**
     * Publishes a domain event to all registered Spring event listeners.
     *
     * @param event the domain event to publish; must not be null
     */
    public void publish(Object event) {
        Objects.requireNonNull(event, "event must not be null");
        applicationEventPublisher.publishEvent(event);
    }
}
