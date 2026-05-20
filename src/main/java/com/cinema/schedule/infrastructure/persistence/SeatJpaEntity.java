package com.cinema.schedule.infrastructure.persistence;

import com.cinema.schedule.domain.CinemaHallId;
import com.cinema.schedule.domain.Seat;
import com.cinema.schedule.domain.SeatId;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

/**
 * JPA entity mapping {@link Seat} to the {@code seats} table.
 */
@Entity
@Table(name = "seats", schema = "schedule")
public class SeatJpaEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "cinema_hall_id", nullable = false)
    private UUID cinemaHallId;

    @Column(name = "row_label", nullable = false, length = 10)
    private String rowLabel;

    @Column(name = "seat_number", nullable = false)
    private int seatNumber;

    /** Required by JPA. */
    protected SeatJpaEntity() {}

    public static SeatJpaEntity toEntity(Seat seat) {
        SeatJpaEntity entity = new SeatJpaEntity();
        entity.id = seat.getId().value();
        entity.cinemaHallId = seat.getCinemaHallId().value();
        entity.rowLabel = seat.getRowLabel();
        entity.seatNumber = seat.getSeatNumber();
        return entity;
    }

    public Seat toDomain() {
        return new Seat(
            new SeatId(id),
            new CinemaHallId(cinemaHallId),
            rowLabel,
            seatNumber
        );
    }

    public UUID getId() { return id; }
    public UUID getCinemaHallId() { return cinemaHallId; }
    public String getRowLabel() { return rowLabel; }
    public int getSeatNumber() { return seatNumber; }
}
