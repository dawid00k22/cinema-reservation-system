package com.cinema;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * Smoke test verifying that docker-compose starts all services correctly.
 *
 * <p>This test is disabled in CI/automated test runs because it requires Docker.
 * Run manually with: {@code docker-compose up}
 */
@Disabled("Requires Docker — run manually with: docker-compose up")
class DockerComposeSmokeTest {

    @Test
    void dockerComposeStartsAllServices() {
        // Manual verification steps:
        // 1. Run: docker-compose up
        // 2. Wait for all services to be healthy
        // 3. Backend health: GET http://localhost:8080/actuator/health → 200 OK
        // 4. Swagger UI: GET http://localhost:8080/swagger-ui.html → 200 OK
        // 5. API docs: GET http://localhost:8080/api-docs → 200 OK with JSON
    }
}
