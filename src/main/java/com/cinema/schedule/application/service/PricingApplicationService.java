package com.cinema.schedule.application.service;

import com.cinema.schedule.application.port.in.ConfigureDiscountUseCase;
import com.cinema.schedule.application.port.in.SetScreeningPriceUseCase;
import com.cinema.schedule.application.port.out.DiscountRuleRepositoryPort;
import com.cinema.schedule.application.port.out.ScreeningRepositoryPort;
import com.cinema.schedule.domain.BasePrice;
import com.cinema.schedule.domain.DiscountRule;
import com.cinema.schedule.domain.Screening;
import com.cinema.schedule.domain.ScreeningId;
import com.cinema.schedule.domain.TicketType;
import com.cinema.shared.domain.NotFoundException;

import java.math.BigDecimal;

/**
 * Application service implementing pricing configuration use cases.
 *
 * <p>Requirements: 6.1–6.5
 */
public class PricingApplicationService implements SetScreeningPriceUseCase, ConfigureDiscountUseCase {

    private final ScreeningRepositoryPort screeningRepository;
    private final DiscountRuleRepositoryPort discountRuleRepository;

    public PricingApplicationService(ScreeningRepositoryPort screeningRepository,
                                     DiscountRuleRepositoryPort discountRuleRepository) {
        this.screeningRepository = screeningRepository;
        this.discountRuleRepository = discountRuleRepository;
    }

    @Override
    public void setPrice(ScreeningId screeningId, BigDecimal price) {
        Screening screening = screeningRepository.findById(screeningId)
            .orElseThrow(() -> NotFoundException.of("Screening", screeningId.value()));

        screening.updateBasePrice(new BasePrice(price));
        screeningRepository.save(screening);
    }

    @Override
    public void configure(TicketType ticketType, BigDecimal fraction) {
        // Validation is performed by DiscountRule constructor
        DiscountRule rule = new DiscountRule(ticketType, fraction);
        discountRuleRepository.save(rule);
    }
}
