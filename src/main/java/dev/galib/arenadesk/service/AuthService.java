package dev.galib.arenadesk.service;

import dev.galib.arenadesk.model.StaffUser;
import dev.galib.arenadesk.repository.UserRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Login with brute-force protection: an account is locked for a while after too many failed attempts. */
public class AuthService {
    static final int MAX_ATTEMPTS = 5;
    static final Duration LOCK_TIME = Duration.ofMinutes(5);

    private final UserRepository users;
    private final Clock clock;
    private final Map<String, Attempts> attempts = new ConcurrentHashMap<>();

    public AuthService(UserRepository users, Clock clock) {
        this.users = users;
        this.clock = clock;
    }

    private record Attempts(int failures, Instant lockedUntil) {
    }

    public StaffUser login(String username, char[] password) {
        try {
            if (username == null || username.isBlank() || password == null || password.length == 0) {
                throw new ServiceException("Please enter your username and password.");
            }
            String key = username.trim().toLowerCase();
            Attempts a = attempts.get(key);
            Instant now = clock.instant();
            if (a != null && a.lockedUntil() != null && now.isBefore(a.lockedUntil())) {
                long mins = Math.max(1, Duration.between(now, a.lockedUntil()).toMinutes());
                throw new ServiceException("Too many failed attempts. Try again in " + mins + " min.");
            }
            StaffUser user = users.findByUsername(key).orElse(null);
            // verify even for unknown users so timing does not reveal which usernames exist
            String hash = user == null ? PasswordHasher.hash("dummy".toCharArray()) : user.passwordHash();
            boolean ok = PasswordHasher.verify(password, hash) && user != null;
            if (!ok) {
                registerFailure(key, now);
                throw new ServiceException("Invalid username or password.");
            }
            if (!user.active()) {
                throw new ServiceException("This account is disabled. Please contact an admin.");
            }
            attempts.remove(key);
            return user;
        } finally {
            if (password != null) {
                Arrays.fill(password, '\0');
            }
        }
    }

    private void registerFailure(String key, Instant now) {
        attempts.compute(key, (k, old) -> {
            int failures = (old == null || old.lockedUntil() != null) ? 1 : old.failures() + 1;
            return failures >= MAX_ATTEMPTS ? new Attempts(0, now.plus(LOCK_TIME)) : new Attempts(failures, null);
        });
    }
}
