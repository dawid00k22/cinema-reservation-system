package com.cinema.identity.application.port.in;

import com.cinema.identity.domain.UserId;

/**
 * Input port for changing a user's password.
 *
 * <p>Requirements: 3.3, 3.4, 3.5, 3.7
 */
public interface ChangePasswordUseCase {

    /**
     * Changes the user's password after verifying the current password.
     *
     * @param command the change-password command
     * @throws com.cinema.shared.domain.NotFoundException   if the user does not exist
     * @throws com.cinema.shared.domain.ValidationException if the current password is wrong
     *         or the new password violates PasswordPolicy
     */
    void change(ChangePasswordCommand command);

    /**
     * Command carrying the data required to change a user's password.
     *
     * @param userId          the user's identifier
     * @param currentPassword the user's current plain-text password
     * @param newPassword     the desired new plain-text password
     */
    record ChangePasswordCommand(UserId userId, String currentPassword, String newPassword) {}
}
