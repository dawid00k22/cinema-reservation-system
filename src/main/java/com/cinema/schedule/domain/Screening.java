package com.cinema.schedule.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * Aggregate root representing a scheduled movie screening.
 *
 * <p>Requirements: 5.1–5.8
 */
public class Screening {

    private final ScreeningId id;
    private final MovieId movieId;
    private final CinemaHallId cinemaHallId;
    private ScreeningTime screeningTime;
    private BasePrice basePrice;
    private ScreeningStatus status;

    private Screening(ScreeningId id, MovieId movieId, CinemaHallId cinemaHallId,
                      ScreeningTime screeningTime, BasePrice basePrice, ScreeningStatus status) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.movieId = Objects.requireNonNull(movieId, "movieId must not be null");
        this.cinemaHallId = Objects.requireNonNull(cinemaHallId, "cinemaHallId must not be null");
        this.screeningTime = Objects.requireNonNull(screeningTime, "screeningTime must not be null");
        this.basePrice = Objects.requireNonNull(basePrice, "basePrice must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
    }

    /**
     * Factory method creating a new SCHEDULED Screening with a generated id.
     */
    public static Screening create(MovieId movieId, CinemaHallId cinemaHallId,
                                   Instant startTime, Instant endTime, BigDecimal basePrice) {
        return new Screening(
            ScreeningId.generate(),
            movieId,
            cinemaHallId,
            new ScreeningTime(startTime, endTime),
            new BasePrice(basePrice),
            ScreeningStatus.SCHEDULED
        );
    }

    /**
     * Reconstitutes a Screening from persisted state.
     */
    public static Screening reconstitute(ScreeningId id, MovieId movieId, CinemaHallId cinemaHallId,
                                         ScreeningTime screeningTime, BasePrice basePrice,
                                         ScreeningStatus status) {
        return new Screening(id, movieId, cinemaHallId, screeningTime, basePrice, status);
    }

    /**
     * Cancels this screening.
     */
    public void cancel() {
        this.status = ScreeningStatus.CANCELLED;
    }

    /**
     * Updates the screening time.
     */
    public void updateTime(ScreeningTime screeningTime) {
        this.screeningTime = Objects.requireNonNull(screeningTime, "screeningTime must not be null");
    }

    /**
     * Updates the base price.
     */
    public void updateBasePrice(BasePrice basePrice) {
        this.basePrice = Objects.requireNonNull(basePrice, "basePrice must not be null");
    }

    // -------------------------------------------------------------------------
    // Accessors
    // -------------------------------------------------------------------------

    public ScreeningId getId() {
        return id;
    }

    public MovieId getMovieId() {
        return movieId;
    }

    public CinemaHallId getCinemaHallId() {
        return cinemaHallId;
    }

    public ScreeningTime getScreeningTime() {
        return screeningTime;
    }

    public BasePrice getBasePrice() {
        return basePrice;
    }

    public ScreeningStatus getStatus() {
        return status;
    }
}
