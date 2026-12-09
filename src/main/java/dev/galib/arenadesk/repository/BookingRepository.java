package dev.galib.arenadesk.repository;

import dev.galib.arenadesk.model.Booking;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BookingRepository {
    List<Booking> findAll();

    List<Booking> findBetween(LocalDate from, LocalDate to);

    List<Booking> findByFacilityAndDate(long facilityId, LocalDate date);

    Optional<Booking> findById(long id);

    boolean existsForFacility(long facilityId);

    boolean existsForCustomer(long customerId);

    Booking save(Booking booking);
}
