package dev.galib.arenadesk.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * A reservation of one facility for one time slot.
 * Price fields are stored so that later rate changes do not alter old bookings.
 */
public record Booking(long id, String reference, long facilityId, long customerId, long createdBy,
                      LocalDate date, LocalTime start, LocalTime end,
                      double basePrice, double discount, double total,
                      BookingStatus status, PaymentStatus paymentStatus, PaymentMethod paymentMethod,
                      String notes, LocalDateTime createdAt) {

    public Booking withId(long newId) {
        return new Booking(newId, reference, facilityId, customerId, createdBy, date, start, end,
                basePrice, discount, total, status, paymentStatus, paymentMethod, notes, createdAt);
    }

    public Booking withStatus(BookingStatus newStatus, PaymentStatus newPayment) {
        return new Booking(id, reference, facilityId, customerId, createdBy, date, start, end,
                basePrice, discount, total, newStatus, newPayment, paymentMethod, notes, createdAt);
    }

    /** True if this booking and the given time range on the same day overlap. */
    public boolean overlaps(LocalDate otherDate, LocalTime otherStart, LocalTime otherEnd) {
        return date.equals(otherDate) && start.isBefore(otherEnd) && end.isAfter(otherStart);
    }

    public double hours() {
        return java.time.Duration.between(start, end).toMinutes() / 60.0;
    }
}
