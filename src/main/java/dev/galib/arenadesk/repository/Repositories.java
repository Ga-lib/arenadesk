package dev.galib.arenadesk.repository;

/** Groups the four repositories so a storage backend can be swapped in one place. */
public record Repositories(FacilityRepository facilities, CustomerRepository customers,
                           UserRepository users, BookingRepository bookings) {
}
