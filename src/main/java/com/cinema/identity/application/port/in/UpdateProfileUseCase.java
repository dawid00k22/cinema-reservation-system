package com.cinema.identity.application.port.in;

import com.cinema.identity.domain.UserId;

/**
 * Input port for updating a user's profile (first name and last name).
 *
 * <p>Requirements: 3.1, 3.2, 3.6
 */
public interface UpdateProfileUseCase {

    /**
     * Updates the user's profile.
     *
     * @param command the update command containing the user's id and new name values
     * @throws com.cinema.shared.domain.NotFoundException   if the user does not exist
     * @throws com.cinema.shared.domain.ValidationException if firstName or lastName is invalid
     */
    void update(UpdateProfileCommand command);

    /**
     * Command carrying the data required to update a user's profile.
     *
     * @param userId    the user's identifier
     * @param firstName the new first name (non-empty, max 100 chars)
     * @param lastName  the new last name (non-empty, max 100 chars)
     */
    record UpdateProfileCommand(UserId userId, String firstName, String lastName) {}
}
