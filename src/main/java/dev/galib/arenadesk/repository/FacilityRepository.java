package dev.galib.arenadesk.repository;

import dev.galib.arenadesk.model.Facility;
import java.util.List;
import java.util.Optional;

public interface FacilityRepository {
    List<Facility> findAll();

    Optional<Facility> findById(long id);

    Facility save(Facility facility);

    void delete(long id);
}
