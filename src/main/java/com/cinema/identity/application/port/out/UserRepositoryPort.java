package com.cinema.identity.application.port.out;

import com.cinema.identity.domain.Email;
import com.cinema.identity.domain.UserAccount;
import com.cinema.identity.domain.UserId;

import java.util.Optional;

/**
 * Output port for persisting and querying {@link UserAccount} aggregates.
 *
 * <p>Requirements: 1.1, 1.2, 2.1, 3.1, 3.3
 */
public interface UserRepositoryPort {

    void save(UserAccount account);

    Optional<UserAccount> findById(UserId id);

    Optional<UserAccount> findByEmail(Email email);

    boolean existsByEmail(Email email);
}
