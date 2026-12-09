package dev.galib.arenadesk.ui;

import dev.galib.arenadesk.AppContext;
import dev.galib.arenadesk.model.StaffUser;
import java.time.LocalDate;
import java.time.LocalTime;

/** What every page can ask of the main window. */
public interface Shell {
    AppContext ctx();

    StaffUser user();

    LocalDate today();

    void navigate(Page page);

    /** Opens the booking dialog, optionally pre-filled with a facility, date, start time and customer. */
    void newBooking(Long facilityId, LocalDate date, LocalTime start, Long customerId);

    default void newBooking(Long facilityId, LocalDate date, LocalTime start) {
        newBooking(facilityId, date, start, null);
    }

    /** Reloads data on all pages after something changed. */
    void dataChanged();
}
