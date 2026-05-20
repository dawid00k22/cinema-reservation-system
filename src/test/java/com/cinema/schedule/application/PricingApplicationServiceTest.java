package com.cinema.schedule.application;

import com.cinema.schedule.application.port.out.DiscountRuleRepositoryPort;
import com.cinema.schedule.application.port.out.ScreeningRepositoryPort;
import com.cinema.schedule.application.service.PricingApplicationService;
import com.cinema.schedule.domain.AgeCategory;
import com.cinema.schedule.domain.BasePrice;
import com.cinema.schedule.domain.CinemaHallId;
import com.cinema.schedule.domain.DiscountRule;
import com.cinema.schedule.domain.Genre;
import com.cinema.schedule.domain.MovieId;
import com.cinema.schedule.domain.Screening;
import com.cinema.schedule.domain.ScreeningId;
import com.cinema.schedule.domain.ScreeningStatus;
import com.cinema.schedule.domain.ScreeningTime;
import com.cinema.schedule.domain.TicketType;
import com.cinema.shared.domain.NotFoundException;
import com.cinema.shared.domain.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for PricingApplicationService.
 *
 * <p>Requirements: 6.1–6.5
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PricingApplicationService")
class PricingApplicationServiceTest {

    @Mock private ScreeningRepositoryPort screeningRepository;
    @Mock private DiscountRuleRepositoryPort discountRuleRepository;

    private PricingApplicationService service;

    private static final Instant START = Instant.parse("2025-06-01T10:00:00Z");
    private static final Instant END = Instant.parse("2025-06-01T12:00:00Z");

    @BeforeEach
    void setUp() {
        service = new PricingApplicationService(screeningRepository, discountRuleRepository);
    }

    private Screening buildScreening(ScreeningId id) {
        return Screening.reconstitute(
            id, MovieId.generate(), CinemaHallId.generate(),
            new ScreeningTime(START, END),
            new BasePrice(new BigDecimal("20.00")),
            ScreeningStatus.SCHEDULED);
    }

    // =========================================================================
    // setPrice
    // =========================================================================

    @Test
    @DisplayName("setPrice valid → screening updated and saved")
    void setPrice_valid_updatedAndSaved() {
        ScreeningId screeningId = ScreeningId.generate();
        Screening screening = buildScreening(screeningId);
        when(screeningRepository.findById(screeningId)).thenReturn(Optional.of(screening));

        service.setPrice(screeningId, new BigDecimal("35.00"));

        assertThat(screening.getBasePrice().amount()).isEqualByComparingTo(new BigDecimal("35.00"));
        verify(screeningRepository).save(screening);
    }

    @Test
    @DisplayName("setPrice screening not found → throws NotFoundException")
    void setPrice_notFound_throwsNotFoundException() {
        ScreeningId screeningId = ScreeningId.generate();
        when(screeningRepository.findById(screeningId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.setPrice(screeningId, new BigDecimal("35.00")))
            .isInstanceOf(NotFoundException.class);
    }

    // =========================================================================
    // configureDiscount
    // =========================================================================

    @Test
    @DisplayName("configureDiscount valid → DiscountRule saved")
    void configureDiscount_valid_saved() {
        service.configure(TicketType.STUDENT, new BigDecimal("0.20"));

        ArgumentCaptor<DiscountRule> captor = ArgumentCaptor.forClass(DiscountRule.class);
        verify(discountRuleRepository).save(captor.capture());
        assertThat(captor.getValue().ticketType()).isEqualTo(TicketType.STUDENT);
        assertThat(captor.getValue().fraction()).isEqualByComparingTo(new BigDecimal("0.20"));
    }

    @Test
    @DisplayName("configureDiscount invalid fraction (>1.0) → throws ValidationException")
    void configureDiscount_invalidFraction_throwsValidationException() {
        assertThatThrownBy(() -> service.configure(TicketType.CHILD, new BigDecimal("1.5")))
            .isInstanceOf(ValidationException.class);
    }
}
