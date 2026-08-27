package pl.lodz.uni.biobank.foam.outbox;

import org.apache.sshd.server.auth.AsyncAuthException;
import org.apache.sshd.server.auth.password.PasswordAuthenticator;
import org.apache.sshd.server.auth.password.PasswordChangeRequiredException;
import org.apache.sshd.server.auth.pubkey.PublickeyAuthenticator;
import org.apache.sshd.server.session.ServerSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.security.PublicKey;
import java.util.Optional;


@Component
public class OutboxAuthenticator implements PasswordAuthenticator, PublickeyAuthenticator {
    private static final Logger log = LoggerFactory.getLogger(OutboxAuthenticator.class);

    // Well-formed BCrypt hash used only to equalize response time when the user does not exist,
    // preventing username enumeration via timing side-channel. Its plaintext is irrelevant.
    private static final String DUMMY_BCRYPT_HASH = "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy";

    private final CegaUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public OutboxAuthenticator(CegaUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public boolean authenticate(String username, String password, ServerSession session) throws PasswordChangeRequiredException {
        log.info("Authenticating user {}", username);
        Optional<CegaUser> user = userRepository.findByUsername(username);

        if (user.isEmpty()) {
            // Run a dummy comparison so a missing user takes the same time as a wrong password.
            passwordEncoder.matches(password, DUMMY_BCRYPT_HASH);
            log.info("User {} has not been authenticated.", username);
            return false;
        }

        boolean valid = passwordEncoder.matches(password, user.get().getPassword());
        if (!valid) {
            log.info("User {} invalid password.", username);
        }
        return valid;
    }

    @Override
    public boolean authenticate(String username, PublicKey key, ServerSession session) throws AsyncAuthException {
        return false;
    }
}
