package dev.galib.arenadesk.model;

import java.time.LocalDate;

public record Customer(long id, String fullName, String phone, String email,
                       MembershipTier tier, LocalDate joinedOn) {

    public Customer withId(long newId) {
        return new Customer(newId, fullName, phone, email, tier, joinedOn);
    }

    @Override
    public String toString() {
        return fullName + " · " + phone;
    }
}
