package com.cinema.schedule.application.port.out;

import com.cinema.schedule.domain.DiscountRule;
import com.cinema.schedule.domain.TicketType;

import java.util.List;
import java.util.Optional;

/**
 * Output port for DiscountRule persistence operations.
 */
public interface DiscountRuleRepositoryPort {

    void save(DiscountRule rule);

    Optional<DiscountRule> findByTicketType(TicketType type);

    List<DiscountRule> findAll();
}
