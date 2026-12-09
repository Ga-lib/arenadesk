package dev.galib.arenadesk.service;

import dev.galib.arenadesk.model.Customer;
import dev.galib.arenadesk.repository.Repositories;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public class CustomerService {
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9 ]{7,16}$");
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final Repositories repos;
    private final Clock clock;

    public CustomerService(Repositories repos, Clock clock) {
        this.repos = repos;
        this.clock = clock;
    }

    public List<Customer> all() {
        return repos.customers().findAll();
    }

    public List<Customer> search(String text) {
        if (text == null || text.isBlank()) {
            return all();
        }
        String q = text.trim().toLowerCase(Locale.ROOT);
        return all().stream()
                .filter(c -> c.fullName().toLowerCase(Locale.ROOT).contains(q) || c.phone().contains(q)
                        || (c.email() != null && c.email().toLowerCase(Locale.ROOT).contains(q)))
                .toList();
    }

    public Customer save(Customer c) {
        String name = c.fullName() == null ? "" : c.fullName().trim();
        String phone = c.phone() == null ? "" : c.phone().trim();
        String email = c.email() == null || c.email().isBlank() ? null : c.email().trim();
        if (name.length() < 2) {
            throw new ServiceException("Please enter the customer's full name.");
        }
        if (!PHONE.matcher(phone).matches()) {
            throw new ServiceException("Phone number must have 7 to 16 digits.");
        }
        if (email != null && !EMAIL.matcher(email).matches()) {
            throw new ServiceException("Please enter a valid email address.");
        }
        repos.customers().findByPhone(phone)
                .filter(other -> other.id() != c.id())
                .ifPresent(other -> {
                    throw new ServiceException("Phone number already belongs to " + other.fullName() + ".");
                });
        LocalDate joined = c.joinedOn() == null ? LocalDate.now(clock) : c.joinedOn();
        return repos.customers().save(new Customer(c.id(), name, phone, email, c.tier(), joined));
    }

    public void delete(long id) {
        if (repos.bookings().existsForCustomer(id)) {
            throw new ServiceException("This customer has bookings and cannot be deleted.");
        }
        repos.customers().delete(id);
    }
}
