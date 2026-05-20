package com.cinema.identity.application.port.out;

import com.cinema.identity.application.UserAccessData;
import com.cinema.identity.domain.AuthToken;
import com.cinema.identity.domain.UserId;
import com.cinema.identity.domain.UserRole;

/**
 * Output port for generating and validating JWT authentication tokens.
 *
 * <p>Requirements: 2.1, 2.4, 2.5, 2.6
 */
public interface TokenProviderPort {

    /**
     * Generates a signed {@link AuthToken} for the given user.
     *
     * @param userId the user's identifier
     * @param role   the user's role
     * @return a new signed {@link AuthToken}
     */
    AuthToken generate(UserId userId, UserRole role);

    /**
     * Validates the raw JWT string and extracts the embedded claims.
     *
     * @param rawToken the raw JWT string
     * @return {@link UserAccessData} containing the extracted UserId and UserRole
     * @throws com.cinema.shared.domain.DomainException if the token is expired or has an invalid signature
     */
    UserAccessData validate(String rawToken);
}
