package dev.galib.arenadesk.repository;

import dev.galib.arenadesk.model.StaffUser;
import java.util.List;
import java.util.Optional;

public interface UserRepository {
    List<StaffUser> findAll();

    Optional<StaffUser> findById(long id);

    Optional<StaffUser> findByUsername(String username);

    StaffUser save(StaffUser user);
}
