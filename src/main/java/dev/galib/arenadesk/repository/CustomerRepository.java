package dev.galib.arenadesk.repository;

import dev.galib.arenadesk.model.Customer;
import java.util.List;
import java.util.Optional;

public interface CustomerRepository {
    List<Customer> findAll();

    Optional<Customer> findById(long id);

    Optional<Customer> findByPhone(String phone);

    Customer save(Customer customer);

    void delete(long id);
}
