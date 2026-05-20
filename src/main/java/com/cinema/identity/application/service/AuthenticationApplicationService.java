package com.cinema.identity.application.service;

import com.cinema.identity.application.port.in.LoginUserUseCase;
import com.cinema.identity.application.port.in.VerifyUserAccessUseCase;
import com.cinema.identity.application.port.out.TokenProviderPort;
import com.cinema.identity.application.port.out.UserRepositoryPort;
import com.cinema.identity.application.UserAccessData;
import com.cinema.identity.domain.AuthToken;
import com.cinema.identity.domain.Email;
import com.cinema.identity.domain.PasswordHasherPort;
import com.cinema.identity.domain.PlainPassword;
import com.cinema.identity.domain.UserAccount;
import com.cinema.identity.domain.UserRole;
import com.cinema.shared.domain.AuthenticationException;
import com.cinema.shared.domain.AuthorizationException;

/**
 * Application service implementing authentication use cases.
 *
 * <p>Implements: {@link LoginUserUseCase}, {@link VerifyUserAccessUseCase}.
 *
 * <p>Requirements: 2.1–2.6
 */
public class AuthenticationApplicationService implements LoginUserUseCase, VerifyUserAccessUseCase {

    private final UserRepositoryPort userRepository;
    private final PasswordHasherPort passwordHasher;
    private final TokenProviderPort tokenProvider;

    public AuthenticationApplicationService(UserRepositoryPort userRepository,
                                             PasswordHasherPort passwordHasher,
                                             TokenProviderPort tokenProvider) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.tokenProvider = tokenProvider;
    }

    // -------------------------------------------------------------------------
    // LoginUserUseCase
    // -------------------------------------------------------------------------

    /**
     * Authenticates the user and returns a signed {@link AuthToken}.
     *
     * <p>Both "unknown email" and "wrong password" cases return the same generic error
     * to prevent user enumeration (req 2.2, 2.3).
     *
     * <p>Requirements: 2.1, 2.2, 2.3
     */
    @Override
    public AuthToken login(LoginCommand command) {
        // Look up account — return generic error if not found (req 2.2)
        UserAccount account = userRepository.findByEmail(new Email(command.email()))
            .orElseThrow(AuthenticationException::invalidCredentials);

        // Verify password — return same generic error if wrong (req 2.3)
        if (!passwordHasher.verify(new PlainPassword(command.plainPassword()), account.getPasswordHash())) {
            throw AuthenticationException.invalidCredentials();
        }

        // Generate and return token (req 2.1)
        return tokenProvider.generate(account.getId(), account.getRole());
    }

    // -------------------------------------------------------------------------
    // VerifyUserAccessUseCase
    // -------------------------------------------------------------------------

    /**
     * Validates the token and enforces role-based access control.
     *
     * <p>Requirements: 2.4, 2.5, 2.6
     */
    @Override
    public UserAccessData verify(String rawToken, UserRole requiredRole) {
        // Validate token — throws AuthenticationException on expired/invalid (req 2.5)
        UserAccessData accessData = tokenProvider.validate(rawToken);

        // Check role — ADMIN satisfies any role requirement; CUSTOMER only satisfies CUSTOMER
        if (!hasRequiredRole(accessData.userRole(), requiredRole)) {
            throw AuthorizationException.accessDenied();
        }

        return accessData;
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    /**
     * Returns {@code true} if the user's actual role satisfies the required role.
     *
     * <p>ADMIN is treated as a super-role that satisfies any requirement.
     */
    private boolean hasRequiredRole(UserRole actualRole, UserRole requiredRole) {
        if (actualRole == UserRole.ADMIN) {
            return true; // ADMIN satisfies any role requirement
        }
        return actualRole == requiredRole;
    }
}
