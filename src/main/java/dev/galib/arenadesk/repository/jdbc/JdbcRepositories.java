package dev.galib.arenadesk.repository.jdbc;

import dev.galib.arenadesk.model.Booking;
import dev.galib.arenadesk.model.BookingStatus;
import dev.galib.arenadesk.model.Customer;
import dev.galib.arenadesk.model.Facility;
import dev.galib.arenadesk.model.MembershipTier;
import dev.galib.arenadesk.model.PaymentMethod;
import dev.galib.arenadesk.model.PaymentStatus;
import dev.galib.arenadesk.model.Role;
import dev.galib.arenadesk.model.StaffUser;
import dev.galib.arenadesk.repository.BookingRepository;
import dev.galib.arenadesk.repository.CustomerRepository;
import dev.galib.arenadesk.repository.FacilityRepository;
import dev.galib.arenadesk.repository.Repositories;
import dev.galib.arenadesk.repository.UserRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Storage backend for MySQL / MariaDB. */
public final class JdbcRepositories {

    private JdbcRepositories() {
    }

    public static Repositories create(Database db) {
        Jdbc jdbc = new Jdbc(db);
        return new Repositories(new Facilities(jdbc), new Customers(jdbc), new Users(jdbc), new Bookings(jdbc));
    }

    static final class Facilities implements FacilityRepository {
        private final Jdbc jdbc;

        Facilities(Jdbc jdbc) {
            this.jdbc = jdbc;
        }

        private static Facility map(ResultSet rs) throws SQLException {
            return new Facility(rs.getLong("id"), rs.getString("name"), rs.getString("type"),
                    rs.getInt("capacity"), rs.getDouble("hourly_rate"), rs.getBoolean("active"),
                    rs.getTime("opens_at").toLocalTime(), rs.getTime("closes_at").toLocalTime());
        }

        public List<Facility> findAll() {
            return jdbc.query("SELECT * FROM facilities ORDER BY id", Facilities::map);
        }

        public Optional<Facility> findById(long id) {
            return jdbc.queryOne("SELECT * FROM facilities WHERE id=?", Facilities::map, id);
        }

        public Facility save(Facility f) {
            if (f.id() == 0) {
                long id = jdbc.insert("INSERT INTO facilities (name, type, capacity, hourly_rate, active, opens_at, closes_at)"
                        + " VALUES (?,?,?,?,?,?,?)", f.name(), f.type(), f.capacity(), f.hourlyRate(), f.active(),
                        f.opensAt(), f.closesAt());
                return f.withId(id);
            }
            jdbc.update("UPDATE facilities SET name=?, type=?, capacity=?, hourly_rate=?, active=?, opens_at=?, closes_at=?"
                    + " WHERE id=?", f.name(), f.type(), f.capacity(), f.hourlyRate(), f.active(),
                    f.opensAt(), f.closesAt(), f.id());
            return f;
        }

        public void delete(long id) {
            jdbc.update("DELETE FROM facilities WHERE id=?", id);
        }
    }

    static final class Customers implements CustomerRepository {
        private final Jdbc jdbc;

        Customers(Jdbc jdbc) {
            this.jdbc = jdbc;
        }

        private static Customer map(ResultSet rs) throws SQLException {
            return new Customer(rs.getLong("id"), rs.getString("full_name"), rs.getString("phone"),
                    rs.getString("email"), MembershipTier.valueOf(rs.getString("tier")),
                    rs.getDate("joined_on").toLocalDate());
        }

        public List<Customer> findAll() {
            return jdbc.query("SELECT * FROM customers ORDER BY full_name", Customers::map);
        }

        public Optional<Customer> findById(long id) {
            return jdbc.queryOne("SELECT * FROM customers WHERE id=?", Customers::map, id);
        }

        public Optional<Customer> findByPhone(String phone) {
            return jdbc.queryOne("SELECT * FROM customers WHERE phone=?", Customers::map, phone);
        }

        public Customer save(Customer c) {
            if (c.id() == 0) {
                long id = jdbc.insert("INSERT INTO customers (full_name, phone, email, tier, joined_on) VALUES (?,?,?,?,?)",
                        c.fullName(), c.phone(), c.email(), c.tier(), c.joinedOn());
                return c.withId(id);
            }
            jdbc.update("UPDATE customers SET full_name=?, phone=?, email=?, tier=? WHERE id=?",
                    c.fullName(), c.phone(), c.email(), c.tier(), c.id());
            return c;
        }

        public void delete(long id) {
            jdbc.update("DELETE FROM customers WHERE id=?", id);
        }
    }

    static final class Users implements UserRepository {
        private final Jdbc jdbc;

        Users(Jdbc jdbc) {
            this.jdbc = jdbc;
        }

        private static StaffUser map(ResultSet rs) throws SQLException {
            return new StaffUser(rs.getLong("id"), rs.getString("username"), rs.getString("password_hash"),
                    rs.getString("full_name"), rs.getString("phone"), Role.valueOf(rs.getString("role")),
                    rs.getBoolean("active"));
        }

        public List<StaffUser> findAll() {
            return jdbc.query("SELECT * FROM staff_users ORDER BY id", Users::map);
        }

        public Optional<StaffUser> findById(long id) {
            return jdbc.queryOne("SELECT * FROM staff_users WHERE id=?", Users::map, id);
        }

        public Optional<StaffUser> findByUsername(String username) {
            return jdbc.queryOne("SELECT * FROM staff_users WHERE LOWER(username)=LOWER(?)", Users::map, username);
        }

        public StaffUser save(StaffUser u) {
            if (u.id() == 0) {
                long id = jdbc.insert("INSERT INTO staff_users (username, password_hash, full_name, phone, role, active)"
                        + " VALUES (?,?,?,?,?,?)", u.username(), u.passwordHash(), u.fullName(), u.phone(), u.role(),
                        u.active());
                return u.withId(id);
            }
            jdbc.update("UPDATE staff_users SET username=?, password_hash=?, full_name=?, phone=?, role=?, active=?"
                    + " WHERE id=?", u.username(), u.passwordHash(), u.fullName(), u.phone(), u.role(), u.active(), u.id());
            return u;
        }
    }

    static final class Bookings implements BookingRepository {
        private final Jdbc jdbc;

        Bookings(Jdbc jdbc) {
            this.jdbc = jdbc;
        }

        private static Booking map(ResultSet rs) throws SQLException {
            String method = rs.getString("payment_method");
            return new Booking(rs.getLong("id"), rs.getString("reference"), rs.getLong("facility_id"),
                    rs.getLong("customer_id"), rs.getLong("created_by"), rs.getDate("booking_date").toLocalDate(),
                    rs.getTime("start_time").toLocalTime(), rs.getTime("end_time").toLocalTime(),
                    rs.getDouble("base_price"), rs.getDouble("discount"), rs.getDouble("total"),
                    BookingStatus.valueOf(rs.getString("status")), PaymentStatus.valueOf(rs.getString("payment_status")),
                    method == null ? null : PaymentMethod.valueOf(method), rs.getString("notes"),
                    rs.getTimestamp("created_at").toLocalDateTime());
        }

        public List<Booking> findAll() {
            return jdbc.query("SELECT * FROM bookings ORDER BY booking_date, start_time", Bookings::map);
        }

        public List<Booking> findBetween(LocalDate from, LocalDate to) {
            return jdbc.query("SELECT * FROM bookings WHERE booking_date BETWEEN ? AND ? ORDER BY booking_date, start_time",
                    Bookings::map, from, to);
        }

        public List<Booking> findByFacilityAndDate(long facilityId, LocalDate date) {
            return jdbc.query("SELECT * FROM bookings WHERE facility_id=? AND booking_date=? ORDER BY start_time",
                    Bookings::map, facilityId, date);
        }

        public Optional<Booking> findById(long id) {
            return jdbc.queryOne("SELECT * FROM bookings WHERE id=?", Bookings::map, id);
        }

        public boolean existsForFacility(long facilityId) {
            return jdbc.exists("SELECT 1 FROM bookings WHERE facility_id=? LIMIT 1", facilityId);
        }

        public boolean existsForCustomer(long customerId) {
            return jdbc.exists("SELECT 1 FROM bookings WHERE customer_id=? LIMIT 1", customerId);
        }

        public Booking save(Booking b) {
            if (b.id() == 0) {
                long id = jdbc.insert("INSERT INTO bookings (reference, facility_id, customer_id, created_by, booking_date,"
                        + " start_time, end_time, base_price, discount, total, status, payment_status, payment_method,"
                        + " notes, created_at) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                        b.reference(), b.facilityId(), b.customerId(), b.createdBy(), b.date(), b.start(), b.end(),
                        b.basePrice(), b.discount(), b.total(), b.status(), b.paymentStatus(), b.paymentMethod(),
                        b.notes(), b.createdAt());
                return b.withId(id);
            }
            jdbc.update("UPDATE bookings SET facility_id=?, customer_id=?, booking_date=?, start_time=?, end_time=?,"
                    + " base_price=?, discount=?, total=?, status=?, payment_status=?, payment_method=?, notes=? WHERE id=?",
                    b.facilityId(), b.customerId(), b.date(), b.start(), b.end(), b.basePrice(), b.discount(),
                    b.total(), b.status(), b.paymentStatus(), b.paymentMethod(), b.notes(), b.id());
            return b;
        }
    }
}
