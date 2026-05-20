package com.cinema.schedule.domain;

import java.util.Objects;

/**
 * Aggregate root representing a movie in the cinema catalog.
 *
 * <p>Requirements: 4.1–4.8
 */
public class Movie {

    private final MovieId id;
    private MovieTitle title;
    private MovieDescription description;
    private Duration duration;
    private Genre genre;
    private AgeCategory ageCategory;
    private boolean active;

    private Movie(MovieId id, MovieTitle title, MovieDescription description,
                  Duration duration, Genre genre, AgeCategory ageCategory, boolean active) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.title = Objects.requireNonNull(title, "title must not be null");
        this.description = Objects.requireNonNull(description, "description must not be null");
        this.duration = Objects.requireNonNull(duration, "duration must not be null");
        this.genre = Objects.requireNonNull(genre, "genre must not be null");
        this.ageCategory = Objects.requireNonNull(ageCategory, "ageCategory must not be null");
        this.active = active;
    }

    /**
     * Factory method creating a new active Movie with a generated id.
     */
    public static Movie create(MovieTitle title, MovieDescription description,
                               Duration duration, Genre genre, AgeCategory ageCategory) {
        return new Movie(MovieId.generate(), title, description, duration, genre, ageCategory, true);
    }

    /**
     * Reconstitutes a Movie from persisted state.
     */
    public static Movie reconstitute(MovieId id, MovieTitle title, MovieDescription description,
                                     Duration duration, Genre genre, AgeCategory ageCategory,
                                     boolean active) {
        return new Movie(id, title, description, duration, genre, ageCategory, active);
    }

    /**
     * Deactivates this movie (soft delete).
     */
    public void deactivate() {
        this.active = false;
    }

    /**
     * Updates all mutable fields of this movie.
     * Validation is performed by the value object constructors.
     */
    public void update(MovieTitle title, MovieDescription description,
                       Duration duration, Genre genre, AgeCategory ageCategory) {
        this.title = Objects.requireNonNull(title, "title must not be null");
        this.description = Objects.requireNonNull(description, "description must not be null");
        this.duration = Objects.requireNonNull(duration, "duration must not be null");
        this.genre = Objects.requireNonNull(genre, "genre must not be null");
        this.ageCategory = Objects.requireNonNull(ageCategory, "ageCategory must not be null");
    }

    // -------------------------------------------------------------------------
    // Accessors
    // -------------------------------------------------------------------------

    public MovieId getId() {
        return id;
    }

    public MovieTitle getTitle() {
        return title;
    }

    public MovieDescription getDescription() {
        return description;
    }

    public Duration getDuration() {
        return duration;
    }

    public Genre getGenre() {
        return genre;
    }

    public AgeCategory getAgeCategory() {
        return ageCategory;
    }

    public boolean isActive() {
        return active;
    }
}
