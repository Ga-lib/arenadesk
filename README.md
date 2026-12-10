# ArenaDesk

[![build](https://github.com/Ga-lib/arenadesk/actions/workflows/build.yml/badge.svg)](https://github.com/Ga-lib/arenadesk/actions/workflows/build.yml)
![Java 17](https://img.shields.io/badge/Java-17-orange)
![Swing](https://img.shields.io/badge/UI-Swing%20(custom%20theme)-4F46E5)
![License: MIT](https://img.shields.io/badge/license-MIT-green)

**A desktop booking and management system for multi-sport venues** (football turfs, tennis and badminton courts, pools, studios).
Front-desk staff book slots on a visual schedule, take payments and check customers in. Admins manage facilities, staff accounts and revenue reports.

The UI is plain Java Swing with a **hand-built flat theme**: custom-painted components, vector icons, charts and a light/dark mode, with **no UI libraries**. The application has **zero runtime dependencies** in demo mode.

> Based on a booking system I originally built for a freelance client. It was rebuilt from scratch and extended as a portfolio project.

![Dashboard](docs/screenshots/dashboard.png)

## Features

| Area | What it does |
|---|---|
| **Visual schedule** | Day planner with one row per facility. Click an empty slot to book it, or click a booking to manage it. Shows a live "now" line, closed hours and hatched inactive facilities. |
| **Conflict-free booking** | Overlap detection, opening-hours checks, a 30-minute grid, 30 min to 4 h length, and no booking in the past. The booking form only offers start times that are still free. |
| **Dynamic pricing** | Peak-hour rate (17:00–22:00, +25% per half hour), weekend surcharge (+10%) and membership discounts (Silver, Gold, Platinum: 5–15%). The price breakdown updates live in the form. |
| **Booking lifecycle** | Confirmed → Checked in → Completed, plus Cancel (paid bookings become *Refunded*), Reschedule (price recalculated) and Take payment (cash, card, bank, wallet). Receipts can be printed or saved as PDF. |
| **Dashboard** | KPI tiles, a 30-day revenue area chart, a booking-status donut, a busiest-hours bar chart and an "up next" list. Charts are drawn with Java2D. |
| **Customers** | Search, a profile panel (lifetime spend, favourite facility, booking history), unique phone numbers, and "book for this customer". |
| **Reports** (admin) | Revenue, bookings, average value and new customers for 7, 30 or 90 days, plus per-facility revenue and utilisation. Export to CSV or print to PDF. |
| **Security** | Salted **PBKDF2-HMAC-SHA256** password hashes, constant-time comparison, account lock after 5 failed logins, passwords wiped from memory, and role-based access (Admin / Front desk). |
| **Storage** | Pluggable repository layer: an **in-memory** store (demo mode, seeded with realistic data) or **MySQL / MariaDB** over JDBC, with the schema created automatically. |
| **UX details** | Light/dark theme (`Ctrl+T`), keyboard shortcuts, toast notifications, inline form validation, sortable and filterable tables, hover states, and CSV export protected against formula injection. |

## Screenshots

| Schedule | New booking with live price |
|---|---|
| ![Schedule](docs/screenshots/schedule.png) | ![New booking](docs/screenshots/new-booking.png) |

| Bookings | Booking details |
|---|---|
| ![Bookings](docs/screenshots/bookings.png) | ![Booking details](docs/screenshots/booking-details.png) |

| Customers | Facilities |
|---|---|
| ![Customers](docs/screenshots/customers.png) | ![Facilities](docs/screenshots/facilities.png) |

| Reports | Login |
|---|---|
| ![Reports](docs/screenshots/reports.png) | ![Login](docs/screenshots/login.png) |

**Dark mode**

| Dashboard | Schedule |
|---|---|
| ![Dashboard dark](docs/screenshots/dashboard-dark.png) | ![Schedule dark](docs/screenshots/schedule-dark.png) |

## Download and run

**[Download arenadesk.jar](https://github.com/Ga-lib/arenadesk/releases/latest/download/arenadesk.jar)** (latest release).
Install Java 17 or newer, then double-click the file or run `java -jar arenadesk.jar`. It opens in demo mode
with sample data. No database or setup needed.

## Quick start

Requirements: **JDK 17+** and **Maven 3.8+**.

```bash
git clone https://github.com/Ga-lib/arenadesk.git
cd arenadesk
mvn package            # builds and runs the tests
java -jar target/arenadesk.jar
```

Or run it straight from Maven with `mvn compile exec:java`.

The app starts in **demo mode** with about two months of sample bookings. Sign in with:

| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `Admin@123` |
| Front desk | `frontdesk` | `Desk@1234` |

### Use MySQL / MariaDB

Copy `arenadesk.properties.example` to `arenadesk.properties` next to the jar and set:

```properties
storage=mysql
db.url=jdbc:mariadb://localhost:3306/arenadesk?createDatabaseIfNotExist=true
db.user=root
db.password=
```

Tables are created on the first start (`src/main/resources/db/schema.sql`), and the two default accounts are added. Any setting can also be passed as a JVM flag, for example `-Darenadesk.storage=mysql`.

## Architecture

```
dev.galib.arenadesk
├── App, AppContext        entry point and manual dependency injection
├── config/                AppConfig: properties file plus -D overrides
├── model/                 immutable records and enums (Booking, Facility, Customer, …)
├── repository/            repository interfaces
│   ├── memory/            in-memory implementation (demo and tests)
│   └── jdbc/              JDBC implementation (prepared statements only)
├── service/               business rules: BookingService, PricingEngine, AuthService, ReportService, …
├── util/                  CsvExporter
└── ui/
    ├── theme/             Palette, Theme (UIManager + Metal), custom ScrollBar/ComboBox/CheckBox UIs
    ├── components/        Button, Card, DataTable, AreaChart, BarChart, DonutChart, Toast, Icons, …
    ├── dialogs/           booking, details, customer, facility, staff dialogs + receipt printing
    └── views/             Dashboard, Schedule, Bookings, Customers, Facilities, Reports, Staff
```

```mermaid
flowchart LR
    UI[Swing views & dialogs] --> S[Services<br/>rules · pricing · auth · reports]
    S --> R{{Repository interfaces}}
    R --> M[(In-memory)]
    R --> J[(MySQL / MariaDB<br/>JDBC)]
```

Design decisions:

- **The UI never touches storage.** Views call services, services depend only on repository interfaces, and the backend is chosen once in `AppContext`.
- **Business rules live in services**, so they are unit-tested without any UI. Time is injected through `java.time.Clock`, which makes date rules testable.
- **Prices are stored on the booking**, so a later rate change never alters past invoices or reports.
- **Slow work runs off the event thread.** Password hashing is deliberately slow, so login runs in a `SwingWorker`.

## Tests

```bash
mvn test
```

31 JUnit 5 tests cover pricing (peak, weekend, discounts), booking rules (overlaps, back-to-back slots, opening hours, past times, lifecycle, refunds, rescheduling, free-slot search), authentication (lockout and unlock, salted hashes, memory wiping), customer and staff validation, and CSV escaping. GitHub Actions runs them on every push.

The README screenshots are made by `src/test/java/.../tools/ScreenshotTour.java`, which renders every screen to PNG (it works headless under `xvfb-run`).

## Keyboard shortcuts

| Keys | Action |
|---|---|
| `Ctrl+N` | New booking |
| `Ctrl+1` … `Ctrl+7` | Switch page |
| `Ctrl+F` | Search bookings |
| `Ctrl+T` | Toggle light/dark theme |
| `F5` | Refresh data |
| `Enter` / double-click | Open the selected row |
| `Esc` | Close dialog |

## Roadmap

- Recurring bookings (weekly league slots)
- Email/SMS booking confirmations
- Flyway migrations and a connection pool for multi-desk installs
- Database-level overlap protection for concurrent desks

## License

MIT © Wakib
