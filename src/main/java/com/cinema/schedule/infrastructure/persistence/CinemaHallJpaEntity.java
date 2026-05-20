package com.cinema.schedule.infrastructure.persistence;

import com.cinema.schedule.domain.CinemaHall;
import com.cinema.schedule.domain.CinemaHallId;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * JPA entity mapping {@link CinemaHall} to the {@code cinema_halls} table.
 */
@Entity
@Table(name = "cinema_halls", schema = "schedule")
public class CinemaHallJpaEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "cinemaHallId", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<SeatJpaEntity> seats = new ArrayList<>();

    /** Required by JPA. */
    protected CinemaHallJpaEntity() {}

    public static CinemaHallJpaEntity toEntity(CinemaHall hall) {
        CinemaHallJpaEntity entity = new CinemaHallJpaEntity();
        entity.id = hall.getId().value();
        entity.name = hall.getName();
        entity.createdAt = Instant.now();
        entity.seats = hall.getSeats().stream()
            .map(SeatJpaEntity::toEntity)
            .collect(Collectors.toList());
        return entity;
    }

    public CinemaHall toDomain() {
        var domainSeats = seats.stream()
            .map(SeatJpaEntity::toDomain)
            .collect(Collectors.toList());
        return CinemaHall.reconstitute(new CinemaHallId(id), name, domainSeats);
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public Instant getCreatedAt() { return createdAt; }
    public List<SeatJpaEntity> getSeats() { return seats; }
}
