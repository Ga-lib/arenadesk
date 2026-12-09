package dev.galib.arenadesk.service;

import dev.galib.arenadesk.model.PaymentMethod;
import java.time.LocalDate;
import java.time.LocalTime;

/** Input for creating or changing a booking. */
public record BookingRequest(long facilityId, long customerId, LocalDate date, LocalTime start, LocalTime end,
                             boolean paidNow, PaymentMethod paymentMethod, String notes) {
}
