package dev.galib.arenadesk.service;

import dev.galib.arenadesk.model.Facility;
import dev.galib.arenadesk.repository.Repositories;
import java.util.List;

public class FacilityService {
    private final Repositories repos;

    public FacilityService(Repositories repos) {
        this.repos = repos;
    }

    public List<Facility> all() {
        return repos.facilities().findAll();
    }

    public List<Facility> bookable() {
        return all().stream().filter(Facility::active).toList();
    }

    public Facility save(Facility f) {
        if (f.name() == null || f.name().isBlank()) {
            throw new ServiceException("Facility name is required.");
        }
        if (f.type() == null || f.type().isBlank()) {
            throw new ServiceException("Facility type is required.");
        }
        if (f.capacity() <= 0 || f.capacity() > 500) {
            throw new ServiceException("Capacity must be between 1 and 500.");
        }
        if (f.hourlyRate() <= 0) {
            throw new ServiceException("Hourly rate must be greater than zero.");
        }
        if (!f.closesAt().isAfter(f.opensAt())) {
            throw new ServiceException("Closing time must be after opening time.");
        }
        boolean duplicate = all().stream()
                .anyMatch(o -> o.id() != f.id() && o.name().equalsIgnoreCase(f.name().trim()));
        if (duplicate) {
            throw new ServiceException("A facility named \"" + f.name().trim() + "\" already exists.");
        }
        return repos.facilities().save(new Facility(f.id(), f.name().trim(), f.type().trim(), f.capacity(),
                f.hourlyRate(), f.active(), f.opensAt(), f.closesAt()));
    }

    /** Facilities with booking history are kept for reports; they can only be deactivated. */
    public void delete(long id) {
        if (repos.bookings().existsForFacility(id)) {
            throw new ServiceException("This facility has bookings. Set it to inactive instead of deleting it.");
        }
        repos.facilities().delete(id);
    }
}
