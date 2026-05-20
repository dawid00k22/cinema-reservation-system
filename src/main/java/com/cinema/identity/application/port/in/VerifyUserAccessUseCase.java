package com.cinema.identity.application.port.in;

import com.cinema.identity.application.UserAccessData;
import com.cinema.identity.domain.UserRole;

/**
 * Input port for verifying a raw JWT token and enforcing role-based access control.
 *
 * <p>Requirements: 2.4, 2.5, 2.6
 */
public interface VerifyUserAccessUseCase {

    /**
     * Validates the token and checks that the user has the required role.
     *
     * @param rawToken     the raw JWT string from the Authorization header
     * @param requiredRole the minimum role required to access the resource
     * @return {@link UserAccessData} containing the extracted UserId and UserRole
     * @throws com.cinema.shared.domain.DomainException if the token is expired or has an invalid signature (401)
     * @throws com.cinema.shared.domain.AuthorizationException if the user's role is insufficient (403)
     */
    UserAccessData verify(String rawToken, UserRole requiredRole);
}
