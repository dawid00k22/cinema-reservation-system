package com.cinema.booking.domain;

import com.cinema.schedule.domain.DiscountRule;
import com.cinema.schedule.domain.TicketType;
import com.cinema.shared.domain.Money;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Domain service that calculates the total price for a list of seat selections.
 *
 * <p>For each seat: finalPrice = round(basePrice * (1 - discountFraction), 2) HALF_UP
 * Total = sum of all finalPrices.
 *
 * <p>Requirements: 6.6, 8.2
 */
public class PricingPolicy {

    /**
     * Calculates the total price for all seat selections.
     *
     * @param selections    the list of seat selections
     * @param basePrice     the base price for the screening
     * @param discountRules the applicable discount rules
     * @return total price (sum of all per-seat final prices)
     */
    public Money calculateTotal(List<SeatSelection> selections, Money basePrice,
                                List<DiscountRule> discountRules) {
        Map<TicketType, BigDecimal> fractionByType = discountRules.stream()
            .collect(Collectors.toMap(DiscountRule::ticketType, DiscountRule::fraction));

        Money total = Money.ZERO;
        for (SeatSelection selection : selections) {
            BigDecimal fraction = fractionByType.getOrDefault(
                selection.ticketType(), BigDecimal.ZERO);
            BigDecimal multiplier = BigDecimal.ONE.subtract(fraction);
            BigDecimal rawPrice = basePrice.getAmount().multiply(multiplier);
            BigDecimal roundedPrice = rawPrice.setScale(2, RoundingMode.HALF_UP);
            total = total.add(new Money(roundedPrice, basePrice.getCurrency()));
        }
        return total;
    }
}
