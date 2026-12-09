package dev.galib.arenadesk.model;

public enum PaymentMethod {
    CASH("Cash"), CARD("Card"), BANK_TRANSFER("Bank transfer"), WALLET("Mobile wallet");

    private final String label;

    PaymentMethod(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
