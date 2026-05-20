package com.cinema.identity.application.port.in;

import com.cinema.identity.domain.Email;
import com.cinema.identity.domain.FirstName;
import com.cinema.identity.domain.LastName;
import com.cinema.identity.domain.UserId;
import com.cinema.identity.domain.UserRole;

/**
 * Input port for retrieving a user account's data.
 *
 * <p>Requirements: 3.1
 */
public interface GetUserAccountUseCase {

    /**
     * Returns the account data for the given user.
     *
     * @param userId the user's identifier
     * @return a {@link UserAccountData} DTO
     * @throws com.cinema.shared.domain.NotFoundException if the user does not exist
     */
    UserAccountData get(UserId userId);

    /**
     * Read-only DTO carrying the user's account data.
     *
     * @param id        the user's identifier
     * @param email     the user's email address
     * @param firstName the user's first name
     * @param lastName  the user's last name
     * @param role      the user's role
     */
    record UserAccountData(UserId id, Email email, FirstName firstName, LastName lastName, UserRole role) {}
}
