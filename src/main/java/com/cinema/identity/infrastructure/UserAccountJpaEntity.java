package com.cinema.identity.infrastructure;

import com.cinema.identity.domain.Email;
import com.cinema.identity.domain.FirstName;
import com.cinema.identity.domain.LastName;
import com.cinema.identity.domain.PasswordHash;
import com.cinema.identity.domain.UserAccount;
import com.cinema.identity.domain.UserId;
import com.cinema.identity.domain.UserRole;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * JPA entity mapping {@link UserAccount} to the {@code user_accounts} table.
 *
 * <p>Uses flat table layout compatible with both H2 (tests) and PostgreSQL (production).
 * Static factory methods handle conversion between domain and persistence representations.
 *
 * <p>Requirements: 1.1, 1.5, 16.2
 */
@Entity
@Table(name = "user_accounts", schema = "identity")
public class UserAccountJpaEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "email", nullable = false, unique = true, length = 254)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "first_name", length = 100)
    private String firstName;

    @Column(name = "last_name", length = 100)
    private String lastName;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private UserRole role;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /** Required by JPA. */
    protected UserAccountJpaEntity() {}

    // -------------------------------------------------------------------------
    // Mapping
    // -------------------------------------------------------------------------

    /**
     * Converts a {@link UserAccount} domain object to a JPA entity.
     */
    public static UserAccountJpaEntity toEntity(UserAccount account) {
        UserAccountJpaEntity entity = new UserAccountJpaEntity();
        entity.id = account.getId().value();
        entity.email = account.getEmail().value();
        entity.passwordHash = account.getPasswordHash().value();
        entity.firstName = account.getFirstName().value();
        entity.lastName = account.getLastName().value();
        entity.role = account.getRole();
        entity.createdAt = account.getCreatedAt();
        return entity;
    }

    /**
     * Converts this JPA entity back to a {@link UserAccount} domain object.
     */
    public UserAccount toDomain() {
        return UserAccount.reconstitute(
            new UserId(id),
            new Email(email),
            new PasswordHash(passwordHash),
            new FirstName(firstName),
            new LastName(lastName),
            role,
            createdAt
        );
    }

    // -------------------------------------------------------------------------
    // Accessors (needed by Spring Data JPA)
    // -------------------------------------------------------------------------

    public UUID getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public UserRole getRole() {
        return role;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
