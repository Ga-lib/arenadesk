package dev.galib.arenadesk.model;

/** A booking joined with its facility and customer, ready for display. */
public record BookingView(Booking booking, Facility facility, Customer customer) {
}
