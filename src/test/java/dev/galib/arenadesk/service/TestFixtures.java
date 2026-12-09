package dev.galib.arenadesk.service;

import dev.galib.arenadesk.model.Customer;
import dev.galib.arenadesk.model.Facility;
import dev.galib.arenadesk.model.MembershipTier;
import dev.galib.arenadesk.model.Role;
import dev.galib.arenadesk.model.StaffUser;
import dev.galib.arenadesk.repository.Repositories;
import dev.galib.arenadesk.repository.memory.InMemoryRepositories;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;

/** Small in-memory world with a fixed clock: Wednesday 10 June 2026, 09:00. */
final class TestFixtures {
    static final ZoneId ZONE = ZoneId.of("UTC");
    static final LocalDate TODAY = LocalDate.of(2026, 6, 10);
    static final Clock CLOCK = Clock.fixed(LocalDateTime.of(TODAY, LocalTime.of(9, 0)).atZone(ZONE).toInstant(), ZONE);

    final Repositories repos = InMemoryRepositories.create();
    final Facility court;
    final Facility closed;
    final Customer standard;
    final Customer gold;
    final StaffUser admin;
    final StaffUser desk;

    TestFixtures() {
        court = repos.facilities().save(new Facility(0, "Court A", "Tennis", 4, 20, true,
                LocalTime.of(8, 0), LocalTime.of(22, 0)));
        closed = repos.facilities().save(new Facility(0, "Old Court", "Squash", 2, 10, false,
                LocalTime.of(8, 0), LocalTime.of(22, 0)));
        standard = repos.customers().save(new Customer(0, "Ana Lopez", "+15550001", null, MembershipTier.STANDARD, TODAY));
        gold = repos.customers().save(new Customer(0, "Ben Cole", "+15550002", null, MembershipTier.GOLD, TODAY));
        admin = repos.users().save(new StaffUser(0, "boss", PasswordHasher.hash("Secret#123".toCharArray()),
                "Boss", "1", Role.ADMIN, true));
        desk = repos.users().save(new StaffUser(0, "desk", PasswordHasher.hash("Desk#1234".toCharArray()),
                "Desk", "2", Role.STAFF, true));
    }

    BookingService bookings() {
        return new BookingService(repos, new PricingEngine(), CLOCK);
    }
}
