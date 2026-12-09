package dev.galib.arenadesk;

import dev.galib.arenadesk.config.AppConfig;
import dev.galib.arenadesk.repository.Repositories;
import dev.galib.arenadesk.repository.jdbc.Database;
import dev.galib.arenadesk.repository.jdbc.JdbcRepositories;
import dev.galib.arenadesk.repository.memory.InMemoryRepositories;
import dev.galib.arenadesk.service.AuthService;
import dev.galib.arenadesk.service.BookingService;
import dev.galib.arenadesk.service.CustomerService;
import dev.galib.arenadesk.service.DemoData;
import dev.galib.arenadesk.service.FacilityService;
import dev.galib.arenadesk.service.PricingEngine;
import dev.galib.arenadesk.service.ReportService;
import dev.galib.arenadesk.service.StaffService;
import java.time.Clock;

/** Wires repositories and services together (manual dependency injection). */
public final class AppContext {
    private final AppConfig config;
    private final Clock clock;
    private final AuthService auth;
    private final BookingService bookings;
    private final FacilityService facilities;
    private final CustomerService customers;
    private final StaffService staff;
    private final ReportService reports;

    public AppContext(AppConfig config, Repositories repos, Clock clock) {
        this.config = config;
        this.clock = clock;
        this.auth = new AuthService(repos.users(), clock);
        this.bookings = new BookingService(repos, new PricingEngine(), clock);
        this.facilities = new FacilityService(repos);
        this.customers = new CustomerService(repos, clock);
        this.staff = new StaffService(repos);
        this.reports = new ReportService(repos, bookings);
    }

    /** Builds the context for the configured storage. Demo mode is seeded with sample data. */
    public static AppContext create(AppConfig config) {
        Clock clock = Clock.systemDefaultZone();
        Repositories repos;
        if (config.storage() == AppConfig.Storage.MYSQL) {
            Database db = new Database(config.dbUrl(), config.dbUser(), config.dbPassword());
            db.migrate();
            repos = JdbcRepositories.create(db);
            DemoData.ensureDefaultUsers(repos);
        } else {
            repos = InMemoryRepositories.create();
            DemoData.seed(repos, clock);
        }
        return new AppContext(config, repos, clock);
    }

    public AppConfig config() { return config; }
    public Clock clock() { return clock; }
    public AuthService auth() { return auth; }
    public BookingService bookings() { return bookings; }
    public FacilityService facilities() { return facilities; }
    public CustomerService customers() { return customers; }
    public StaffService staff() { return staff; }
    public ReportService reports() { return reports; }
}
