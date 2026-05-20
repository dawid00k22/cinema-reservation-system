package com.cinema.identity.domain;

/**
 * Domain port for password hashing and verification.
 *
 * <p>Defined in the domain layer because {@link UserAccount#changePassword} calls it directly.
 * The implementation (e.g., BCrypt) resides in the infrastructure layer.
 *
 * <p>Requirements: 1.5, 2.1, 3.3
 */
public interface PasswordHasherPort {

    /**
     * Hashes the given plain-text password using an irreversible algorithm.
     *
     * @param password the plain-text password to hash (never persisted)
     * @return the resulting {@link PasswordHash}
     */
    PasswordHash hash(PlainPassword password);

    /**
     * Verifies whether the given plain-text password matches the stored hash.
     *
     * @param password the plain-text password to verify
     * @param hash     the stored hash to compare against
     * @return {@code true} if the password matches the hash, {@code false} otherwise
     */
    boolean verify(PlainPassword password, PasswordHash hash);
}
