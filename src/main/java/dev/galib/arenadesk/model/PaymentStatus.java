package dev.galib.arenadesk.model;

public enum PaymentStatus {
    PAID, PENDING, REFUNDED;

    public String label() {
        return name().charAt(0) + name().substring(1).toLowerCase();
    }

    @Override
    public String toString() {
        return label();
    }
}
