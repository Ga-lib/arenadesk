package dev.galib.arenadesk.model;

/** A person who can log in. The password is stored only as a salted hash. */
public record StaffUser(long id, String username, String passwordHash, String fullName,
                        String phone, Role role, boolean active) {

    public StaffUser withId(long newId) {
        return new StaffUser(newId, username, passwordHash, fullName, phone, role, active);
    }

    public StaffUser withPasswordHash(String hash) {
        return new StaffUser(id, username, hash, fullName, phone, role, active);
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
}
