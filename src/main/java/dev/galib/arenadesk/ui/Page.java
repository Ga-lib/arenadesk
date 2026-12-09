package dev.galib.arenadesk.ui;

import dev.galib.arenadesk.ui.components.Icons;

public enum Page {
    DASHBOARD("Dashboard", Icons.DASHBOARD, false, "ctrl 1"),
    SCHEDULE("Schedule", Icons.CALENDAR, false, "ctrl 2"),
    BOOKINGS("Bookings", Icons.TICKET, false, "ctrl 3"),
    CUSTOMERS("Customers", Icons.USERS, false, "ctrl 4"),
    FACILITIES("Facilities", Icons.BUILDING, false, "ctrl 5"),
    REPORTS("Reports", Icons.CHART, true, "ctrl 6"),
    STAFF("Staff", Icons.SHIELD, true, "ctrl 7");

    public final String title;
    public final Icons.Painter icon;
    public final boolean adminOnly;
    public final String shortcut;

    Page(String title, Icons.Painter icon, boolean adminOnly, String shortcut) {
        this.title = title;
        this.icon = icon;
        this.adminOnly = adminOnly;
        this.shortcut = shortcut;
    }
}
