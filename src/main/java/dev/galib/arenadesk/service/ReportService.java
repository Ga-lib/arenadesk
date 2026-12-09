package dev.galib.arenadesk.service;

import dev.galib.arenadesk.model.Booking;
import dev.galib.arenadesk.model.BookingStatus;
import dev.galib.arenadesk.model.BookingView;
import dev.galib.arenadesk.model.Facility;
import dev.galib.arenadesk.model.PaymentStatus;
import dev.galib.arenadesk.repository.Repositories;
import java.time.Duration;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Numbers for the dashboard and the reports screen. */
public class ReportService {
    private final Repositories repos;
    private final BookingService bookings;

    public ReportService(Repositories repos, BookingService bookings) {
        this.repos = repos;
        this.bookings = bookings;
    }

    public record Summary(int bookings, int cancelled, double revenue, double outstanding,
                          double utilisationPercent, int newCustomers) {
    }

    public record FacilityStats(Facility facility, int bookings, double hours, double revenue,
                                double utilisationPercent) {
    }

    public record DayRevenue(LocalDate day, double revenue) {
    }

    /** Revenue counts paid bookings only; refunded ones are excluded. */
    public Summary summary(LocalDate from, LocalDate to) {
        List<Booking> list = repos.bookings().findBetween(from, to);
        List<Booking> live = list.stream().filter(b -> b.status() != BookingStatus.CANCELLED).toList();
        double revenue = live.stream().filter(b -> b.paymentStatus() == PaymentStatus.PAID)
                .mapToDouble(Booking::total).sum();
        double outstanding = live.stream().filter(b -> b.paymentStatus() == PaymentStatus.PENDING)
                .mapToDouble(Booking::total).sum();
        double booked = live.stream().mapToDouble(Booking::hours).sum();
        double open = openHours(from, to, repos.facilities().findAll().stream().filter(Facility::active).toList());
        int newCustomers = (int) repos.customers().findAll().stream()
                .filter(c -> !c.joinedOn().isBefore(from) && !c.joinedOn().isAfter(to)).count();
        return new Summary(live.size(), list.size() - live.size(), PricingEngine.round(revenue),
                PricingEngine.round(outstanding), open == 0 ? 0 : 100 * booked / open, newCustomers);
    }

    public List<FacilityStats> byFacility(LocalDate from, LocalDate to) {
        Map<Long, List<Booking>> grouped = repos.bookings().findBetween(from, to).stream()
                .filter(b -> b.status() != BookingStatus.CANCELLED)
                .collect(Collectors.groupingBy(Booking::facilityId));
        List<FacilityStats> out = new ArrayList<>();
        for (Facility f : repos.facilities().findAll()) {
            List<Booking> bs = grouped.getOrDefault(f.id(), List.of());
            double hours = bs.stream().mapToDouble(Booking::hours).sum();
            double revenue = bs.stream().filter(b -> b.paymentStatus() == PaymentStatus.PAID)
                    .mapToDouble(Booking::total).sum();
            double open = openHours(from, to, List.of(f));
            out.add(new FacilityStats(f, bs.size(), hours, PricingEngine.round(revenue),
                    open == 0 ? 0 : 100 * hours / open));
        }
        out.sort((a, b) -> Double.compare(b.revenue(), a.revenue()));
        return out;
    }

    public List<DayRevenue> dailyRevenue(LocalDate from, LocalDate to) {
        Map<LocalDate, Double> days = new LinkedHashMap<>();
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            days.put(d, 0.0);
        }
        repos.bookings().findBetween(from, to).stream()
                .filter(b -> b.status() != BookingStatus.CANCELLED && b.paymentStatus() == PaymentStatus.PAID)
                .forEach(b -> days.merge(b.date(), b.total(), Double::sum));
        return days.entrySet().stream().map(e -> new DayRevenue(e.getKey(), PricingEngine.round(e.getValue())))
                .toList();
    }

    /** Bookings per hour of day (index 0-23), for the "busiest hours" chart. */
    public int[] hourlyLoad(LocalDate from, LocalDate to) {
        int[] load = new int[24];
        for (Booking b : repos.bookings().findBetween(from, to)) {
            if (b.status() == BookingStatus.CANCELLED) {
                continue;
            }
            for (int h = b.start().getHour(); h < 24 && java.time.LocalTime.of(h, 0).isBefore(b.end()); h++) {
                load[h]++;
            }
        }
        return load;
    }

    public List<BookingView> upcoming(LocalDate today, int limit) {
        return bookings.list(today, today.plusDays(7)).stream()
                .filter(v -> v.booking().status() == BookingStatus.CONFIRMED)
                .sorted((a, b) -> {
                    int c = a.booking().date().compareTo(b.booking().date());
                    return c != 0 ? c : a.booking().start().compareTo(b.booking().start());
                })
                .limit(limit)
                .toList();
    }

    private static double openHours(LocalDate from, LocalDate to, List<Facility> facilities) {
        long days = ChronoUnit.DAYS.between(from, to) + 1;
        return facilities.stream()
                .mapToDouble(f -> Duration.between(f.opensAt(), f.closesAt()).toMinutes() / 60.0 * days)
                .sum();
    }
}
