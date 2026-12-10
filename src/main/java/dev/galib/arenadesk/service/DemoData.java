package dev.galib.arenadesk.service;

import dev.galib.arenadesk.model.Booking;
import dev.galib.arenadesk.model.BookingStatus;
import dev.galib.arenadesk.model.Customer;
import dev.galib.arenadesk.model.Facility;
import dev.galib.arenadesk.model.MembershipTier;
import dev.galib.arenadesk.model.PaymentMethod;
import dev.galib.arenadesk.model.PaymentStatus;
import dev.galib.arenadesk.model.Role;
import dev.galib.arenadesk.model.StaffUser;
import dev.galib.arenadesk.repository.Repositories;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Random;

/** Fills an empty store with realistic sample data, so the app can be explored right away. */
public final class DemoData {
    public static final String ADMIN_USER = "admin";
    public static final String ADMIN_PASSWORD = "Admin@123";
    public static final String STAFF_USER = "frontdesk";
    public static final String STAFF_PASSWORD = "Desk@1234";

    private DemoData() {
    }

    /** Creates the two default accounts when no users exist (first start). */
    public static void ensureDefaultUsers(Repositories repos) {
        if (!repos.users().findAll().isEmpty()) {
            return;
        }
        repos.users().save(new StaffUser(0, ADMIN_USER, PasswordHasher.hash(ADMIN_PASSWORD.toCharArray()),
                "Sara Rahman", "+880 1711 000111", Role.ADMIN, true));
        repos.users().save(new StaffUser(0, STAFF_USER, PasswordHasher.hash(STAFF_PASSWORD.toCharArray()),
                "Imran Hossain", "+880 1711 000222", Role.STAFF, true));
    }

    public static void seed(Repositories repos, Clock clock) {
        ensureDefaultUsers(repos);
        if (!repos.facilities().findAll().isEmpty()) {
            return;
        }
        LocalTime six = LocalTime.of(6, 0);
        LocalTime eleven = LocalTime.of(23, 0);
        List<Facility> facilities = List.of(
                new Facility(0, "Turf Pitch 1", "Football", 22, 60, true, six, eleven),
                new Facility(0, "Turf Pitch 2", "Football", 14, 45, true, six, eleven),
                new Facility(0, "Centre Court", "Tennis", 4, 25, true, LocalTime.of(7, 0), LocalTime.of(22, 0)),
                new Facility(0, "Indoor Court A", "Badminton", 4, 18, true, six, eleven),
                new Facility(0, "Indoor Court B", "Badminton", 4, 18, true, six, eleven),
                new Facility(0, "Aqua Lane Pool", "Swimming", 30, 40, true, six, LocalTime.of(21, 0)),
                new Facility(0, "Studio One", "Fitness studio", 25, 30, true, six, LocalTime.of(22, 0)),
                new Facility(0, "Squash Box", "Squash", 2, 15, false, LocalTime.of(8, 0), LocalTime.of(22, 0)))
                .stream().map(repos.facilities()::save).toList();

        LocalDate today = LocalDate.now(clock);
        String[] names = {"Nadia Karim", "Arif Chowdhury", "Hannah Miller", "Tanvir Ahmed", "Oliver Smith",
            "Ayesha Siddiqua", "Ethan Brooks", "Farhan Rahman", "Emily Clarke", "Sadia Islam", "James Wilson",
            "Mehedi Hasan", "Lucy Bennett", "Nusrat Jahan", "Daniel Hughes", "Rakib Hossain", "Charlotte Evans",
            "Rina Das"};
        MembershipTier[] tiers = MembershipTier.values();
        Random rnd = new Random(42);
        List<Customer> customers = new java.util.ArrayList<>();
        for (int i = 0; i < names.length; i++) {
            String first = names[i].split(" ")[0].toLowerCase();
            customers.add(repos.customers().save(new Customer(0, names[i],
                    String.format("+880 17%02d %06d", 10 + i, 100_000 + rnd.nextInt(900_000)),
                    first + "@example.com", tiers[rnd.nextInt(tiers.length)], today.minusDays(rnd.nextInt(150)))));
        }

        PricingEngine pricing = new PricingEngine();
        long staffId = repos.users().findByUsername(STAFF_USER).orElseThrow().id();
        PaymentMethod[] methods = PaymentMethod.values();
        int[] popularHours = {6, 7, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 16, 17, 17, 18, 18, 18, 19, 19, 19, 20, 20, 21};
        for (int day = -62; day <= 7; day++) {
            LocalDate date = today.plusDays(day);
            int count = 26 + rnd.nextInt(10) + (date.getDayOfWeek().getValue() >= 5 ? 8 : 0);
            for (int n = 0; n < count; n++) {
                Facility f = facilities.get(rnd.nextInt(facilities.size() - 1));
                int hour = popularHours[rnd.nextInt(popularHours.length)];
                LocalTime start = LocalTime.of(hour, rnd.nextBoolean() ? 0 : 30);
                LocalTime end = start.plusMinutes(60L + 30L * rnd.nextInt(3));
                if (start.isBefore(f.opensAt()) || end.isAfter(f.closesAt()) || end.isBefore(start)) {
                    continue;
                }
                boolean clash = repos.bookings().findByFacilityAndDate(f.id(), date).stream()
                        .anyMatch(b -> b.status().holdsSlot() && b.overlaps(date, start, end));
                if (clash) {
                    continue;
                }
                Customer c = customers.get(rnd.nextInt(customers.size()));
                PricingEngine.Quote q = pricing.quote(f, date, start, end, c.tier());
                BookingStatus status;
                PaymentStatus pay;
                boolean past = LocalDateTime.of(date, end).isBefore(LocalDateTime.now(clock));
                if (rnd.nextInt(100) < 7) {
                    status = BookingStatus.CANCELLED;
                    pay = rnd.nextBoolean() ? PaymentStatus.REFUNDED : PaymentStatus.PENDING;
                } else if (past) {
                    status = BookingStatus.COMPLETED;
                    pay = PaymentStatus.PAID;
                } else {
                    status = BookingStatus.CONFIRMED;
                    pay = rnd.nextInt(100) < 55 ? PaymentStatus.PAID : PaymentStatus.PENDING;
                }
                String ref = String.format("AD-%s-%04X", date.format(java.time.format.DateTimeFormatter
                        .ofPattern("yyMMdd")), rnd.nextInt(0xFFFF));
                repos.bookings().save(new Booking(0, ref, f.id(), c.id(), staffId, date, start, end, q.base(),
                        q.discount(), q.total(), status, pay,
                        pay == PaymentStatus.PENDING ? null : methods[rnd.nextInt(methods.length)], null,
                        LocalDateTime.of(date.minusDays(1 + rnd.nextInt(5)), LocalTime.of(10, 0))));
            }
        }
    }
}
