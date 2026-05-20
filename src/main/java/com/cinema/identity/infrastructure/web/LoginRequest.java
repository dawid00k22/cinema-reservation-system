package com.cinema.identity.infrastructure.web;

import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for user login.
 *
 * <p>Requirements: 2.1, 2.2, 2.3
 */
public record LoginRequest(
    @NotBlank(message = "Email must not be blank")
    String email,

    @NotBlank(message = "Password must not be blank")
    String password
) {}
