package dev.galib.arenadesk.model;

public enum BookingStatus {
    CONFIRMED, CHECKED_IN, COMPLETED, CANCELLED;

    public String label() {
        String s = name().replace('_', ' ').toLowerCase();
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    /** True when the booking still blocks its time slot. */
    public boolean holdsSlot() {
        return this != CANCELLED;
    }

    @Override
    public String toString() {
        return label();
    }
}
