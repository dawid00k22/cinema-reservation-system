package com.cinema.identity.infrastructure;

import com.cinema.identity.domain.PasswordHash;
import com.cinema.identity.domain.PasswordHasherPort;
import com.cinema.identity.domain.PlainPassword;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Component;

/**
 * Infrastructure adapter implementing {@link PasswordHasherPort} using jBCrypt.
 *
 * <p>Uses BCrypt with a randomly generated salt for each hash, making rainbow-table
 * attacks infeasible. The work factor is controlled by {@link BCrypt#gensalt()}.
 *
 * <p>Requirements: 1.5, 2.1, 3.3
 */
@Component
public class BCryptPasswordHasherAdapter implements PasswordHasherPort {

    @Override
    public PasswordHash hash(PlainPassword password) {
        String hashed = BCrypt.hashpw(password.value(), BCrypt.gensalt());
        return new PasswordHash(hashed);
    }

    @Override
    public boolean verify(PlainPassword password, PasswordHash hash) {
        return BCrypt.checkpw(password.value(), hash.value());
    }
}
