package com.cinema.shared.infrastructure.jackson;

import com.cinema.shared.domain.Money;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for Money JSON serialization.
 */
class MoneySerializationTest {

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @Test
    void money_serializesToAmountAndCurrencyFields() throws Exception {
        Money money = Money.of(new BigDecimal("15.00"));

        String json = objectMapper.writeValueAsString(money);
        JsonNode node = objectMapper.readTree(json);

        assertThat(node.has("amount")).isTrue();
        assertThat(node.get("amount").decimalValue()).isEqualByComparingTo(new BigDecimal("15.00"));
        assertThat(node.has("currency")).isTrue();
        // Currency serializes as its currency code string
        assertThat(node.get("currency").asText()).contains("PLN");
    }

    @Test
    void money_serializedJson_containsExpectedStructure() throws Exception {
        Money money = Money.of(new BigDecimal("15.00"));

        String json = objectMapper.writeValueAsString(money);

        // Verify the JSON contains the expected amount and currency
        assertThat(json).contains("15.00");
        assertThat(json).contains("PLN");
    }

    @Test
    void money_withDifferentAmounts_serializeCorrectly() throws Exception {
        Money zero = Money.ZERO;
        Money large = Money.of(new BigDecimal("999.99"));

        String zeroJson = objectMapper.writeValueAsString(zero);
        String largeJson = objectMapper.writeValueAsString(large);

        JsonNode zeroNode = objectMapper.readTree(zeroJson);
        JsonNode largeNode = objectMapper.readTree(largeJson);

        assertThat(zeroNode.get("amount").decimalValue()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(largeNode.get("amount").decimalValue()).isEqualByComparingTo(new BigDecimal("999.99"));
    }
}
