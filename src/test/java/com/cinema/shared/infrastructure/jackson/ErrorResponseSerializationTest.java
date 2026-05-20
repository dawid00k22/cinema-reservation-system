package com.cinema.shared.infrastructure.jackson;

import com.cinema.shared.infrastructure.GlobalExceptionHandler;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for ErrorResponse JSON serialization.
 */
class ErrorResponseSerializationTest {

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @Test
    void errorResponse_roundTrip_allFieldsEqual() throws Exception {
        Instant timestamp = Instant.parse("2024-06-15T10:30:00Z");
        GlobalExceptionHandler.ErrorResponse original = new GlobalExceptionHandler.ErrorResponse(
            timestamp, 404, "Not Found", "Resource not found",
            List.of(new GlobalExceptionHandler.ViolationDto("field", "must not be null")),
            "/api/test");

        String json = objectMapper.writeValueAsString(original);
        GlobalExceptionHandler.ErrorResponse deserialized =
            objectMapper.readValue(json, GlobalExceptionHandler.ErrorResponse.class);

        assertThat(deserialized.timestamp()).isEqualTo(original.timestamp());
        assertThat(deserialized.status()).isEqualTo(original.status());
        assertThat(deserialized.error()).isEqualTo(original.error());
        assertThat(deserialized.message()).isEqualTo(original.message());
        assertThat(deserialized.path()).isEqualTo(original.path());
        assertThat(deserialized.violations()).hasSize(1);
        assertThat(deserialized.violations().get(0).field()).isEqualTo("field");
        assertThat(deserialized.violations().get(0).message()).isEqualTo("must not be null");
    }

    @Test
    void instantFields_serializeAsIso8601Strings_notTimestamps() throws Exception {
        Instant timestamp = Instant.parse("2024-06-15T10:30:00Z");
        GlobalExceptionHandler.ErrorResponse response = new GlobalExceptionHandler.ErrorResponse(
            timestamp, 500, "Error", "Something went wrong", List.of(), "/api/test");

        String json = objectMapper.writeValueAsString(response);
        JsonNode node = objectMapper.readTree(json);

        // timestamp field must be a string, not a number
        assertThat(node.get("timestamp").isTextual()).isTrue();
        assertThat(node.get("timestamp").asText()).contains("2024-06-15");
        assertThat(node.get("timestamp").asText()).contains("T");
    }
}
