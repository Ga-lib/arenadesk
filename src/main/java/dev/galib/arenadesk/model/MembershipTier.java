package dev.galib.arenadesk.model;

/** Customer loyalty tier. Each tier gives a discount on the booking price. */
public enum MembershipTier {
    STANDARD(0), SILVER(5), GOLD(10), PLATINUM(15);

    private final int discountPercent;

    MembershipTier(int discountPercent) {
        this.discountPercent = discountPercent;
    }

    public int discountPercent() {
        return discountPercent;
    }

    @Override
    public String toString() {
        return name().charAt(0) + name().substring(1).toLowerCase();
    }
}
