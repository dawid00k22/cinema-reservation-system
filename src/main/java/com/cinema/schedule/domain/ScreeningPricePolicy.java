package com.cinema.schedule.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Domain service that calculates the final price for a seat based on base price and discount.
 *
 * <p>FinalPrice = round(basePrice.amount * (1 - discountRule.fraction), 2) HALF_UP
 *
 * <p>Requirements: 6.6
 */
public class ScreeningPricePolicy {

    /**
     * Calculates the final price after applying the discount rule.
     *
     * @param basePrice    the base price of the screening
     * @param discountRule the discount rule to apply
     * @return the final price rounded to 2 decimal places (HALF_UP)
     */
    public BigDecimal calculateFinalPrice(BasePrice basePrice, DiscountRule discountRule) {
        BigDecimal multiplier = BigDecimal.ONE.subtract(discountRule.fraction());
        return basePrice.amount()
            .multiply(multiplier)
            .setScale(2, RoundingMode.HALF_UP);
    }
}
