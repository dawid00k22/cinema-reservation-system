package com.cinema.schedule.domain;

import com.cinema.shared.domain.ValidationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for Movie aggregate and related value objects.
 *
 * <p>Requirements: 4.1–4.8
 */
@DisplayName("Movie domain")
class MovieTest {

    private static final MovieTitle VALID_TITLE = new MovieTitle("Inception");
    private static final MovieDescription VALID_DESC = new MovieDescription("A mind-bending thriller.");
    private static final Duration VALID_DURATION = new Duration(148);
    private static final Genre VALID_GENRE = Genre.THRILLER;
    private static final AgeCategory VALID_AGE = AgeCategory.PG_13;

    // =========================================================================
    // Movie.create()
    // =========================================================================

    @Test
    @DisplayName("create() with valid fields produces active movie with non-null id")
    void create_validFields_activeMovieWithId() {
        Movie movie = Movie.create(VALID_TITLE, VALID_DESC, VALID_DURATION, VALID_GENRE, VALID_AGE);

        assertThat(movie.getId()).isNotNull();
        assertThat(movie.isActive()).isTrue();
        assertThat(movie.getTitle()).isEqualTo(VALID_TITLE);
        assertThat(movie.getDescription()).isEqualTo(VALID_DESC);
        assertThat(movie.getDuration()).isEqualTo(VALID_DURATION);
        assertThat(movie.getGenre()).isEqualTo(VALID_GENRE);
        assertThat(movie.getAgeCategory()).isEqualTo(VALID_AGE);
    }

    // =========================================================================
    // Movie.deactivate()
    // =========================================================================

    @Test
    @DisplayName("deactivate() sets active to false")
    void deactivate_setsActiveFalse() {
        Movie movie = Movie.create(VALID_TITLE, VALID_DESC, VALID_DURATION, VALID_GENRE, VALID_AGE);

        movie.deactivate();

        assertThat(movie.isActive()).isFalse();
    }

    // =========================================================================
    // Movie.update() — validation via value objects
    // =========================================================================

    @Test
    @DisplayName("update() with empty title throws ValidationException")
    void update_emptyTitle_throwsValidationException() {
        Movie movie = Movie.create(VALID_TITLE, VALID_DESC, VALID_DURATION, VALID_GENRE, VALID_AGE);

        assertThatThrownBy(() ->
            movie.update(new MovieTitle(""), VALID_DESC, VALID_DURATION, VALID_GENRE, VALID_AGE))
            .isInstanceOf(ValidationException.class);
    }

    // =========================================================================
    // Duration validation
    // =========================================================================

    @Test
    @DisplayName("Duration(0) throws ValidationException")
    void duration_zero_throwsValidationException() {
        assertThatThrownBy(() -> new Duration(0))
            .isInstanceOf(ValidationException.class);
    }

    @Test
    @DisplayName("Duration(1) is valid")
    void duration_one_isValid() {
        Duration d = new Duration(1);
        assertThat(d.minutes()).isEqualTo(1);
    }

    @Test
    @DisplayName("Duration(600) is valid")
    void duration_sixHundred_isValid() {
        Duration d = new Duration(600);
        assertThat(d.minutes()).isEqualTo(600);
    }

    @Test
    @DisplayName("Duration(601) throws ValidationException")
    void duration_sixHundredOne_throwsValidationException() {
        assertThatThrownBy(() -> new Duration(601))
            .isInstanceOf(ValidationException.class);
    }

    // =========================================================================
    // BasePrice validation
    // =========================================================================

    @Test
    @DisplayName("BasePrice(0) throws ValidationException")
    void basePrice_zero_throwsValidationException() {
        assertThatThrownBy(() -> new BasePrice(BigDecimal.ZERO))
            .isInstanceOf(ValidationException.class);
    }

    @Test
    @DisplayName("BasePrice(0.01) is valid")
    void basePrice_minValue_isValid() {
        BasePrice price = new BasePrice(new BigDecimal("0.01"));
        assertThat(price.amount()).isEqualByComparingTo(new BigDecimal("0.01"));
    }

    @Test
    @DisplayName("BasePrice(999_999_999.99) is valid")
    void basePrice_maxValue_isValid() {
        BasePrice price = new BasePrice(new BigDecimal("999999999.99"));
        assertThat(price.amount()).isEqualByComparingTo(new BigDecimal("999999999.99"));
    }
}
