package com.cinema.identity.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA repository for {@link UserAccountJpaEntity}.
 *
 * <p>Requirements: 1.1, 1.2, 2.1, 3.1
 */
public interface UserAccountJpaRepository extends JpaRepository<UserAccountJpaEntity, UUID> {

    /**
     * Finds a user account by email address.
     *
     * @param email the email address to search for
     * @return an {@link Optional} containing the entity if found
     */
    Optional<UserAccountJpaEntity> findByEmail(String email);

    /**
     * Checks whether a user account with the given email address exists.
     *
     * @param email the email address to check
     * @return {@code true} if an account with this email exists
     */
    boolean existsByEmail(String email);
}
