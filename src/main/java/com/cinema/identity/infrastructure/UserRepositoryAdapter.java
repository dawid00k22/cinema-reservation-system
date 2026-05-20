package com.cinema.identity.infrastructure;

import com.cinema.identity.application.port.out.UserRepositoryPort;
import com.cinema.identity.domain.Email;
import com.cinema.identity.domain.UserAccount;
import com.cinema.identity.domain.UserId;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Infrastructure adapter implementing {@link UserRepositoryPort} via Spring Data JPA.
 *
 * <p>Delegates all persistence operations to {@link UserAccountJpaRepository} and
 * maps between {@link UserAccount} domain objects and {@link UserAccountJpaEntity}.
 *
 * <p>Requirements: 1.1, 1.2, 2.1, 3.1, 3.3, 16.2
 */
@Component
public class UserRepositoryAdapter implements UserRepositoryPort {

    private final UserAccountJpaRepository jpaRepository;

    public UserRepositoryAdapter(UserAccountJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void save(UserAccount account) {
        jpaRepository.save(UserAccountJpaEntity.toEntity(account));
    }

    @Override
    public Optional<UserAccount> findById(UserId id) {
        return jpaRepository.findById(id.value())
            .map(UserAccountJpaEntity::toDomain);
    }

    @Override
    public Optional<UserAccount> findByEmail(Email email) {
        return jpaRepository.findByEmail(email.value())
            .map(UserAccountJpaEntity::toDomain);
    }

    @Override
    public boolean existsByEmail(Email email) {
        return jpaRepository.existsByEmail(email.value());
    }
}
