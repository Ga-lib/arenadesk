package dev.galib.arenadesk.repository.memory;

import dev.galib.arenadesk.model.Booking;
import dev.galib.arenadesk.model.Customer;
import dev.galib.arenadesk.model.Facility;
import dev.galib.arenadesk.model.StaffUser;
import dev.galib.arenadesk.repository.BookingRepository;
import dev.galib.arenadesk.repository.CustomerRepository;
import dev.galib.arenadesk.repository.FacilityRepository;
import dev.galib.arenadesk.repository.Repositories;
import dev.galib.arenadesk.repository.UserRepository;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Storage backend that keeps everything in memory. Used for demo mode and unit tests. */
public final class InMemoryRepositories {

    private InMemoryRepositories() {
    }

    public static Repositories create() {
        return new Repositories(new Facilities(), new Customers(), new Users(), new Bookings());
    }

    static final class Facilities implements FacilityRepository {
        private final InMemoryStore<Facility> store = new InMemoryStore<>(Facility::id);

        public List<Facility> findAll() {
            return store.all();
        }

        public Optional<Facility> findById(long id) {
            return store.get(id);
        }

        public Facility save(Facility f) {
            return store.save(f, f::withId);
        }

        public void delete(long id) {
            store.remove(id);
        }
    }

    static final class Customers implements CustomerRepository {
        private final InMemoryStore<Customer> store = new InMemoryStore<>(Customer::id);

        public List<Customer> findAll() {
            return store.values().stream().sorted(Comparator.comparing(Customer::fullName)).toList();
        }

        public Optional<Customer> findById(long id) {
            return store.get(id);
        }

        public Optional<Customer> findByPhone(String phone) {
            return store.values().stream().filter(c -> c.phone().equals(phone)).findFirst();
        }

        public Customer save(Customer c) {
            return store.save(c, c::withId);
        }

        public void delete(long id) {
            store.remove(id);
        }
    }

    static final class Users implements UserRepository {
        private final InMemoryStore<StaffUser> store = new InMemoryStore<>(StaffUser::id);

        public List<StaffUser> findAll() {
            return store.all();
        }

        public Optional<StaffUser> findById(long id) {
            return store.get(id);
        }

        public Optional<StaffUser> findByUsername(String username) {
            return store.values().stream().filter(u -> u.username().equalsIgnoreCase(username)).findFirst();
        }

        public StaffUser save(StaffUser u) {
            return store.save(u, u::withId);
        }
    }

    static final class Bookings implements BookingRepository {
        private final InMemoryStore<Booking> store = new InMemoryStore<>(Booking::id);

        public List<Booking> findAll() {
            return store.all();
        }

        public List<Booking> findBetween(LocalDate from, LocalDate to) {
            return store.values().stream()
                    .filter(b -> !b.date().isBefore(from) && !b.date().isAfter(to))
                    .toList();
        }

        public List<Booking> findByFacilityAndDate(long facilityId, LocalDate date) {
            return store.values().stream()
                    .filter(b -> b.facilityId() == facilityId && b.date().equals(date))
                    .toList();
        }

        public Optional<Booking> findById(long id) {
            return store.get(id);
        }

        public boolean existsForFacility(long facilityId) {
            return store.values().stream().anyMatch(b -> b.facilityId() == facilityId);
        }

        public boolean existsForCustomer(long customerId) {
            return store.values().stream().anyMatch(b -> b.customerId() == customerId);
        }

        public Booking save(Booking b) {
            return store.save(b, b::withId);
        }
    }
}
