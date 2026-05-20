package com.cinema.schedule.infrastructure.persistence;

import com.cinema.schedule.domain.BasePrice;
import com.cinema.schedule.domain.CinemaHallId;
import com.cinema.schedule.domain.MovieId;
import com.cinema.schedule.domain.Screening;
import com.cinema.schedule.domain.ScreeningId;
import com.cinema.schedule.domain.ScreeningStatus;
import com.cinema.schedule.domain.ScreeningTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * JPA entity mapping {@link Screening} to the {@code screenings} table.
 */
@Entity
@Table(name = "screenings", schema = "schedule")
public class ScreeningJpaEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "movie_id", nullable = false)
    private UUID movieId;

    @Column(name = "cinema_hall_id", nullable = false)
    private UUID cinemaHallId;

    @Column(name = "start_time", nullable = false)
    private Instant startTime;

    @Column(name = "end_time", nullable = false)
    private Instant endTime;

    @Column(name = "base_price", nullable = false, precision = 15, scale = 2)
    private BigDecimal basePrice;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ScreeningStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /** Required by JPA. */
    protected ScreeningJpaEntity() {}

    public static ScreeningJpaEntity toEntity(Screening screening) {
        ScreeningJpaEntity entity = new ScreeningJpaEntity();
        entity.id = screening.getId().value();
        entity.movieId = screening.getMovieId().value();
        entity.cinemaHallId = screening.getCinemaHallId().value();
        entity.startTime = screening.getScreeningTime().startTime();
        entity.endTime = screening.getScreeningTime().endTime();
        entity.basePrice = screening.getBasePrice().amount();
        entity.status = screening.getStatus();
        entity.createdAt = Instant.now();
        entity.updatedAt = Instant.now();
        return entity;
    }

    public Screening toDomain() {
        return Screening.reconstitute(
            new ScreeningId(id),
            new MovieId(movieId),
            new CinemaHallId(cinemaHallId),
            new ScreeningTime(startTime, endTime),
            new BasePrice(basePrice),
            status
        );
    }

    public UUID getId() { return id; }
    public UUID getMovieId() { return movieId; }
    public UUID getCinemaHallId() { return cinemaHallId; }
    public Instant getStartTime() { return startTime; }
    public Instant getEndTime() { return endTime; }
    public BigDecimal getBasePrice() { return basePrice; }
    public ScreeningStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
