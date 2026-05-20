package com.cinema.booking.infrastructure.event;

import com.cinema.booking.application.port.out.ReservationRepositoryPort;
import com.cinema.booking.domain.Reservation;
import com.cinema.booking.domain.ReservationCancelled;
import com.cinema.schedule.domain.ScreeningCancelled;
import com.cinema.shared.infrastructure.event.DeadLetterStore;
import com.cinema.shared.infrastructure.event.RetryableEventListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

/**
 * Listens to {@link ScreeningCancelled} events from the Schedule Management Context
 * and cancels all active reservations for the affected screening.
 *
 * <p>Requirements: 15.3
 */
@Component
public class ScreeningCancelledEventListener extends RetryableEventListener {

    private static final Logger log = LoggerFactory.getLogger(ScreeningCancelledEventListener.class);

    private final ReservationRepositoryPort reservationRepository;
    private final ApplicationEventPublisher eventPublisher;

    public ScreeningCancelledEventListener(ReservationRepositoryPort reservationRepository,
                                           ApplicationEventPublisher eventPublisher,
                                           DeadLetterStore deadLetterStore) {
        super(deadLetterStore);
        this.reservationRepository = reservationRepository;
        this.eventPublisher = eventPublisher;
    }

    @EventListener
    public void onScreeningCancelled(ScreeningCancelled event) {
        handleWithRetry(event, () -> {
            List<Reservation> activeReservations =
                reservationRepository.findActiveByScreeningId(event.screeningId());

            Instant cancelledAt = event.cancelledAt();

            for (Reservation reservation : activeReservations) {
                try {
                    reservation.cancel();
                    reservationRepository.save(reservation);

                    eventPublisher.publishEvent(new ReservationCancelled(
                        reservation.getId(),
                        reservation.getUserId(),
                        reservation.getScreeningId(),
                        cancelledAt));

                    log.info("Cancelled reservation {} due to screening cancellation {}",
                        reservation.getId().value(), event.screeningId().value());
                } catch (Exception e) {
                    log.warn("Could not cancel reservation {} for screening {}: {}",
                        reservation.getId().value(), event.screeningId().value(), e.getMessage());
                }
            }
        });
    }
}
