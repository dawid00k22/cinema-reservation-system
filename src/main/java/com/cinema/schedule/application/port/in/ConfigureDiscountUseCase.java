package com.cinema.schedule.application.port.in;

import com.cinema.schedule.domain.TicketType;

import java.math.BigDecimal;

/**
 * Input port for configuring discount rules per ticket type.
 *
 * <p>Requirements: 6.4, 6.5
 */
public interface ConfigureDiscountUseCase {

    void configure(TicketType ticketType, BigDecimal fraction);
}
