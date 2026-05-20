package com.cinema.identity.infrastructure.web;

import com.cinema.identity.domain.UserRole;

import java.time.Instant;

/**
 * Response DTO for successful login.
 *
 * <p>Requirements: 2.1
 */
public record LoginResponse(
    String token,
    Instant expiresAt,
    UserRole role
) {}
