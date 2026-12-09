package dev.galib.arenadesk.model;

import java.time.LocalTime;

/**
 * A bookable space such as a court, pool or studio.
 *
 * @param id          database id (0 for a facility that is not saved yet)
 * @param name        display name, e.g. "Court A"
 * @param type        category, e.g. "Football", "Tennis"
 * @param capacity    maximum number of people
 * @param hourlyRate  base price for one hour
 * @param active      inactive facilities cannot be booked (maintenance etc.)
 * @param opensAt     first bookable time of the day
 * @param closesAt    last bookable time of the day
 */
public record Facility(long id, String name, String type, int capacity, double hourlyRate,
                       boolean active, LocalTime opensAt, LocalTime closesAt) {

    public Facility withId(long newId) {
        return new Facility(newId, name, type, capacity, hourlyRate, active, opensAt, closesAt);
    }

    @Override
    public String toString() {
        return name + " (" + type + ")";
    }
}
