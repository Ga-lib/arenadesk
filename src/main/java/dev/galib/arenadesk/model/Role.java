package dev.galib.arenadesk.model;

/** Access level of a staff account. */
public enum Role {
    ADMIN("Admin"),
    STAFF("Front desk");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
