package com.cinema.schedule.infrastructure.persistence;

import com.cinema.schedule.application.port.out.DiscountRuleRepositoryPort;
import com.cinema.schedule.domain.DiscountRule;
import com.cinema.schedule.domain.TicketType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Infrastructure adapter implementing {@link DiscountRuleRepositoryPort} via Spring Data JPA.
 */
@Component
public class DiscountRuleRepositoryAdapter implements DiscountRuleRepositoryPort {

    private final DiscountRuleJpaRepository jpaRepository;

    public DiscountRuleRepositoryAdapter(DiscountRuleJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void save(DiscountRule rule) {
        jpaRepository.save(DiscountRuleJpaEntity.toEntity(rule));
    }

    @Override
    public Optional<DiscountRule> findByTicketType(TicketType type) {
        return jpaRepository.findByTicketType(type)
            .map(DiscountRuleJpaEntity::toDomain);
    }

    @Override
    public List<DiscountRule> findAll() {
        return jpaRepository.findAll().stream()
            .map(DiscountRuleJpaEntity::toDomain)
            .collect(Collectors.toList());
    }
}
