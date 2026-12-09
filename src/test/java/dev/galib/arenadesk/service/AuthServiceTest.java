package dev.galib.arenadesk.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class AuthServiceTest {

    /** Clock whose time can be moved forward in a test. */
    private static final class MutableClock extends Clock {
        private final AtomicReference<Instant> now = new AtomicReference<>(TestFixtures.CLOCK.instant());

        void advance(Duration d) {
            now.updateAndGet(i -> i.plus(d));
        }

        public ZoneId getZone() {
            return TestFixtures.ZONE;
        }

        public Clock withZone(ZoneId zone) {
            return this;
        }

        public Instant instant() {
            return now.get();
        }
    }

    private final TestFixtures fx = new TestFixtures();
    private final MutableClock clock = new MutableClock();
    private final AuthService auth = new AuthService(fx.repos.users(), clock);

    @Test
    void validCredentialsLogIn() {
        assertEquals("boss", auth.login("BOSS", "Secret#123".toCharArray()).username());
    }

    @Test
    void wrongPasswordFails() {
        assertThrows(ServiceException.class, () -> auth.login("boss", "wrong".toCharArray()));
    }

    @Test
    void accountLocksAfterFiveFailuresAndUnlocksLater() {
        for (int i = 0; i < AuthService.MAX_ATTEMPTS; i++) {
            assertThrows(ServiceException.class, () -> auth.login("boss", "nope".toCharArray()));
        }
        ServiceException locked = assertThrows(ServiceException.class,
                () -> auth.login("boss", "Secret#123".toCharArray()));
        assertTrue(locked.getMessage().contains("Too many"));
        clock.advance(AuthService.LOCK_TIME.plusSeconds(1));
        assertEquals("boss", auth.login("boss", "Secret#123".toCharArray()).username());
    }

    @Test
    void passwordArrayIsWipedAfterLogin() {
        char[] pw = "Secret#123".toCharArray();
        auth.login("boss", pw);
        assertFalse(new String(pw).contains("Secret"));
    }

    @Test
    void hashesAreSaltedAndVerifiable() {
        String a = PasswordHasher.hash("same".toCharArray());
        String b = PasswordHasher.hash("same".toCharArray());
        assertFalse(a.equals(b));
        assertTrue(PasswordHasher.verify("same".toCharArray(), a));
        assertFalse(PasswordHasher.verify("other".toCharArray(), a));
    }
}
