package com.cinema.identity.infrastructure.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for changing user password.
 *
 * <p>Requirements: 3.3, 3.4, 3.5
 */
public record ChangePasswordRequest(
    @NotBlank(message = "Current password must not be blank")
    String currentPassword,

    @NotBlank(message = "New password must not be blank")
    @Size(min = 8, max = 128, message = "New password must be between 8 and 128 characters")
    String newPassword
) {}
