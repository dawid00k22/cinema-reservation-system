package com.cinema.schedule.infrastructure.persistence;

import com.cinema.schedule.domain.AgeCategory;
import com.cinema.schedule.domain.Duration;
import com.cinema.schedule.domain.Genre;
import com.cinema.schedule.domain.Movie;
import com.cinema.schedule.domain.MovieDescription;
import com.cinema.schedule.domain.MovieId;
import com.cinema.schedule.domain.MovieTitle;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * JPA entity mapping {@link Movie} to the {@code movies} table.
 */
@Entity
@Table(name = "movies", schema = "schedule")
public class MovieJpaEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "duration_min", nullable = false)
    private int durationMin;

    @Enumerated(EnumType.STRING)
    @Column(name = "genre", nullable = false, length = 50)
    private Genre genre;

    @Enumerated(EnumType.STRING)
    @Column(name = "age_category", nullable = false, length = 10)
    private AgeCategory ageCategory;

    @Column(name = "active", nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /** Required by JPA. */
    protected MovieJpaEntity() {}

    public static MovieJpaEntity toEntity(Movie movie) {
        MovieJpaEntity entity = new MovieJpaEntity();
        entity.id = movie.getId().value();
        entity.title = movie.getTitle().value();
        entity.description = movie.getDescription().value();
        entity.durationMin = movie.getDuration().minutes();
        entity.genre = movie.getGenre();
        entity.ageCategory = movie.getAgeCategory();
        entity.active = movie.isActive();
        entity.createdAt = Instant.now();
        entity.updatedAt = Instant.now();
        return entity;
    }

    public Movie toDomain() {
        return Movie.reconstitute(
            new MovieId(id),
            new MovieTitle(title),
            new MovieDescription(description),
            new Duration(durationMin),
            genre,
            ageCategory,
            active
        );
    }

    public UUID getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getDurationMin() { return durationMin; }
    public Genre getGenre() { return genre; }
    public AgeCategory getAgeCategory() { return ageCategory; }
    public boolean isActive() { return active; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
