package dev.galib.arenadesk.service;

import dev.galib.arenadesk.model.Booking;
import dev.galib.arenadesk.model.BookingStatus;
import dev.galib.arenadesk.model.BookingView;
import dev.galib.arenadesk.model.Customer;
import dev.galib.arenadesk.model.Facility;
import dev.galib.arenadesk.model.PaymentStatus;
import dev.galib.arenadesk.model.StaffUser;
import dev.galib.arenadesk.repository.Repositories;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Creates, changes and cancels bookings and enforces all booking rules. */
public class BookingService {
    static final Duration MIN_LENGTH = Duration.ofMinutes(30);
    static final Duration MAX_LENGTH = Duration.ofHours(4);
    private static final String REF_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final Repositories repos;
    private final PricingEngine pricing;
    private final Clock clock;

    public BookingService(Repositories repos, PricingEngine pricing, Clock clock) {
        this.repos = repos;
        this.pricing = pricing;
        this.clock = clock;
    }

    public PricingEngine.Quote quote(BookingRequest r) {
        Facility f = facility(r.facilityId());
        Customer c = customer(r.customerId());
        return pricing.quote(f, r.date(), r.start(), r.end(), c.tier());
    }

    /** Validates and saves a new booking. Synchronized so two desks cannot take the same slot at once. */
    public synchronized Booking create(BookingRequest r, StaffUser by) {
        Facility f = facility(r.facilityId());
        Customer c = customer(r.customerId());
        validate(r, f, 0, true);
        PricingEngine.Quote q = pricing.quote(f, r.date(), r.start(), r.end(), c.tier());
        Booking b = new Booking(0, newReference(r.date()), f.id(), c.id(), by.id(), r.date(), r.start(), r.end(),
                q.base(), q.discount(), q.total(), BookingStatus.CONFIRMED,
                r.paidNow() ? PaymentStatus.PAID : PaymentStatus.PENDING,
                r.paidNow() ? r.paymentMethod() : null, clean(r.notes()), LocalDateTime.now(clock));
        return repos.bookings().save(b);
    }

    /** Moves a booking to another facility, day or time. The price is recalculated. */
    public synchronized Booking reschedule(long bookingId, BookingRequest r) {
        Booking old = booking(bookingId);
        if (old.status() != BookingStatus.CONFIRMED) {
            throw new ServiceException("Only confirmed bookings can be changed.");
        }
        Facility f = facility(r.facilityId());
        Customer c = customer(r.customerId());
        validate(r, f, bookingId, true);
        PricingEngine.Quote q = pricing.quote(f, r.date(), r.start(), r.end(), c.tier());
        PaymentStatus pay = r.paidNow() ? PaymentStatus.PAID : old.paymentStatus();
        Booking b = new Booking(old.id(), old.reference(), f.id(), c.id(), old.createdBy(), r.date(), r.start(),
                r.end(), q.base(), q.discount(), q.total(), old.status(), pay,
                r.paidNow() ? r.paymentMethod() : old.paymentMethod(), clean(r.notes()), old.createdAt());
        return repos.bookings().save(b);
    }

    public Booking cancel(long bookingId) {
        Booking b = booking(bookingId);
        if (b.status() == BookingStatus.CANCELLED) {
            throw new ServiceException("This booking is already cancelled.");
        }
        if (b.status() == BookingStatus.COMPLETED) {
            throw new ServiceException("A completed booking cannot be cancelled.");
        }
        PaymentStatus pay = b.paymentStatus() == PaymentStatus.PAID ? PaymentStatus.REFUNDED : b.paymentStatus();
        return repos.bookings().save(b.withStatus(BookingStatus.CANCELLED, pay));
    }

    public Booking checkIn(long bookingId) {
        Booking b = booking(bookingId);
        if (b.status() != BookingStatus.CONFIRMED) {
            throw new ServiceException("Only confirmed bookings can be checked in.");
        }
        if (!b.date().equals(LocalDate.now(clock))) {
            throw new ServiceException("Check-in is only possible on the day of the booking.");
        }
        return repos.bookings().save(b.withStatus(BookingStatus.CHECKED_IN, b.paymentStatus()));
    }

    public Booking complete(long bookingId) {
        Booking b = booking(bookingId);
        if (b.status() != BookingStatus.CHECKED_IN) {
            throw new ServiceException("Check the customer in before completing the booking.");
        }
        if (b.paymentStatus() != PaymentStatus.PAID) {
            throw new ServiceException("Collect the payment before completing the booking.");
        }
        return repos.bookings().save(b.withStatus(BookingStatus.COMPLETED, PaymentStatus.PAID));
    }

    public Booking markPaid(long bookingId, dev.galib.arenadesk.model.PaymentMethod method) {
        Booking b = booking(bookingId);
        if (b.status() == BookingStatus.CANCELLED) {
            throw new ServiceException("A cancelled booking cannot be paid.");
        }
        if (b.paymentStatus() == PaymentStatus.PAID) {
            throw new ServiceException("This booking is already paid.");
        }
        Booking paid = new Booking(b.id(), b.reference(), b.facilityId(), b.customerId(), b.createdBy(), b.date(),
                b.start(), b.end(), b.basePrice(), b.discount(), b.total(), b.status(), PaymentStatus.PAID, method,
                b.notes(), b.createdAt());
        return repos.bookings().save(paid);
    }

    /** All bookings in a date range, joined with facility and customer, newest day first. */
    public List<BookingView> list(LocalDate from, LocalDate to) {
        Map<Long, Facility> facilities = repos.facilities().findAll().stream()
                .collect(Collectors.toMap(Facility::id, Function.identity()));
        Map<Long, Customer> customers = repos.customers().findAll().stream()
                .collect(Collectors.toMap(Customer::id, Function.identity()));
        return repos.bookings().findBetween(from, to).stream()
                .map(b -> new BookingView(b, facilities.get(b.facilityId()), customers.get(b.customerId())))
                .sorted(Comparator.comparing((BookingView v) -> v.booking().date()).reversed()
                        .thenComparing(v -> v.booking().start()))
                .toList();
    }

    public List<BookingView> forDay(LocalDate day) {
        return list(day, day);
    }

    public List<BookingView> history(long customerId) {
        return list(LocalDate.of(2000, 1, 1), LocalDate.of(2100, 1, 1)).stream()
                .filter(v -> v.booking().customerId() == customerId)
                .toList();
    }

    /** Free 30-minute start times for a facility on a day (used by the booking form). */
    public List<LocalTime> freeStartTimes(long facilityId, LocalDate date) {
        Facility f = facility(facilityId);
        List<Booking> taken = repos.bookings().findByFacilityAndDate(facilityId, date).stream()
                .filter(b -> b.status().holdsSlot()).toList();
        List<LocalTime> free = new ArrayList<>();
        for (LocalTime t = f.opensAt(); t.plus(MIN_LENGTH).compareTo(f.closesAt()) <= 0; t = t.plusMinutes(30)) {
            LocalTime s = t;
            if (taken.stream().noneMatch(b -> b.overlaps(date, s, s.plus(MIN_LENGTH)))) {
                free.add(t);
            }
            if (t.equals(LocalTime.of(23, 30))) {
                break;
            }
        }
        return free;
    }

    private void validate(BookingRequest r, Facility f, long ignoreId, boolean checkPast) {
        if (r.date() == null || r.start() == null || r.end() == null) {
            throw new ServiceException("Date, start time and end time are required.");
        }
        if (!r.end().isAfter(r.start())) {
            throw new ServiceException("End time must be after start time.");
        }
        if (r.start().getMinute() % 30 != 0 || r.end().getMinute() % 30 != 0) {
            throw new ServiceException("Bookings start and end on the hour or half hour.");
        }
        Duration length = Duration.between(r.start(), r.end());
        if (length.compareTo(MIN_LENGTH) < 0 || length.compareTo(MAX_LENGTH) > 0) {
            throw new ServiceException("A booking must be between 30 minutes and 4 hours.");
        }
        if (checkPast && LocalDateTime.of(r.date(), r.start()).isBefore(LocalDateTime.now(clock))) {
            throw new ServiceException("You cannot book a time that has already passed.");
        }
        if (!f.active()) {
            throw new ServiceException(f.name() + " is closed for maintenance and cannot be booked.");
        }
        if (r.start().isBefore(f.opensAt()) || r.end().isAfter(f.closesAt())) {
            throw new ServiceException(f.name() + " is open from " + f.opensAt() + " to " + f.closesAt() + ".");
        }
        repos.bookings().findByFacilityAndDate(f.id(), r.date()).stream()
                .filter(b -> b.id() != ignoreId && b.status().holdsSlot())
                .filter(b -> b.overlaps(r.date(), r.start(), r.end()))
                .findFirst()
                .ifPresent(b -> {
                    throw new ServiceException(f.name() + " is already booked from " + b.start() + " to " + b.end()
                            + " (" + b.reference() + ").");
                });
    }

    private Facility facility(long id) {
        return repos.facilities().findById(id).orElseThrow(() -> new ServiceException("Please choose a facility."));
    }

    private Customer customer(long id) {
        return repos.customers().findById(id).orElseThrow(() -> new ServiceException("Please choose a customer."));
    }

    private Booking booking(long id) {
        return repos.bookings().findById(id).orElseThrow(() -> new ServiceException("Booking not found."));
    }

    private static String clean(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    private static String newReference(LocalDate date) {
        StringBuilder sb = new StringBuilder("AD-").append(date.format(DateTimeFormatter.ofPattern("yyMMdd"))).append('-');
        for (int i = 0; i < 4; i++) {
            sb.append(REF_CHARS.charAt(RANDOM.nextInt(REF_CHARS.length())));
        }
        return sb.toString();
    }
}
