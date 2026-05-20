package com.cinema.schedule.infrastructure.persistence;

import com.cinema.schedule.domain.TicketType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Spring Data JPA repository for {@link DiscountRuleJpaEntity}.
 */
public interface DiscountRuleJpaRepository extends JpaRepository<DiscountRuleJpaEntity, TicketType> {

    Optional<DiscountRuleJpaEntity> findByTicketType(TicketType ticketType);
}
