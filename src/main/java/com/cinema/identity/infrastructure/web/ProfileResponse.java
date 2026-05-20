package com.cinema.identity.infrastructure.web;

import com.cinema.identity.domain.UserRole;

import java.util.UUID;

/**
 * Response DTO for user profile data.
 *
 * <p>Requirements: 3.1
 */
public record ProfileResponse(
    UUID userId,
    String email,
    String firstName,
    String lastName,
    UserRole role
) {}
