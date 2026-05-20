package com.cinema.schedule.infrastructure.persistence;

import com.cinema.schedule.domain.DiscountRule;
import com.cinema.schedule.domain.TicketType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * JPA entity mapping {@link DiscountRule} to the {@code discount_rules} table.
 */
@Entity
@Table(name = "discount_rules", schema = "schedule")
public class DiscountRuleJpaEntity {

    @Id
    @Enumerated(EnumType.STRING)
    @Column(name = "ticket_type", nullable = false, length = 20)
    private TicketType ticketType;

    @Column(name = "discount_fraction", nullable = false, precision = 4, scale = 3)
    private BigDecimal discountFraction;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /** Required by JPA. */
    protected DiscountRuleJpaEntity() {}

    public static DiscountRuleJpaEntity toEntity(DiscountRule rule) {
        DiscountRuleJpaEntity entity = new DiscountRuleJpaEntity();
        entity.ticketType = rule.ticketType();
        entity.discountFraction = rule.fraction();
        entity.updatedAt = Instant.now();
        return entity;
    }

    public DiscountRule toDomain() {
        return new DiscountRule(ticketType, discountFraction);
    }

    public TicketType getTicketType() { return ticketType; }
    public BigDecimal getDiscountFraction() { return discountFraction; }
    public Instant getUpdatedAt() { return updatedAt; }
}
