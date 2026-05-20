package com.cinema.identity.application;

import com.cinema.identity.domain.UserId;
import com.cinema.identity.domain.UserRole;

/**
 * DTO carrying the access data extracted from a validated JWT token.
 *
 * <p>Shared between {@link com.cinema.identity.application.port.in.VerifyUserAccessUseCase}
 * and {@link com.cinema.identity.application.port.out.TokenProviderPort} to avoid
 * cross-dependency between input and output port packages.
 *
 * <p>Requirements: 2.4, 2.5, 2.6
 *
 * @param userId   the authenticated user's identifier
 * @param userRole the authenticated user's role
 */
public record UserAccessData(UserId userId, UserRole userRole) {}
