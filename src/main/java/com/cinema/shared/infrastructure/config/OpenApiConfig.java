package com.cinema.shared.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI / Swagger UI configuration.
 *
 * <p>Exposes API documentation at {@code /api-docs} and Swagger UI at {@code /swagger-ui.html}.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI cinemaOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Cinema Reservation System API")
                .version("1.0.0")
                .description("REST API for cinema ticket reservation and sales"));
    }
}
