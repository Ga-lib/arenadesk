package dev.galib.arenadesk.ui.views;

import dev.galib.arenadesk.model.BookingStatus;
import dev.galib.arenadesk.model.BookingView;
import dev.galib.arenadesk.service.ReportService;
import dev.galib.arenadesk.ui.Page;
import dev.galib.arenadesk.ui.Shell;
import dev.galib.arenadesk.ui.components.AreaChart;
import dev.galib.arenadesk.ui.components.BarChart;
import dev.galib.arenadesk.ui.components.Button;
import dev.galib.arenadesk.ui.components.Card;
import dev.galib.arenadesk.ui.components.DataTable;
import dev.galib.arenadesk.ui.components.DonutChart;
import dev.galib.arenadesk.ui.components.Icons;
import dev.galib.arenadesk.ui.components.KpiCard;
import dev.galib.arenadesk.ui.components.ListTableModel;
import dev.galib.arenadesk.ui.components.Money;
import dev.galib.arenadesk.ui.components.Ui;
import dev.galib.arenadesk.ui.theme.Palette;
import dev.galib.arenadesk.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;

/** Overview: key numbers, revenue trend, booking mix, busiest hours and what is coming up next. */
public class DashboardView extends View {
    private final JPanel body = Ui.transparent(new GridBagLayout());

    public DashboardView(Shell shell) {
        super(shell);
        Button newBooking = new Button("New booking", Button.Kind.PRIMARY, Icons.PLUS);
        newBooking.setToolTipText("Ctrl+N");
        newBooking.addActionListener(e -> shell.newBooking(null, null, null));
        Button schedule = new Button("Open schedule", Button.Kind.SECONDARY, Icons.CALENDAR);
        schedule.addActionListener(e -> shell.navigate(Page.SCHEDULE));
        String hello = greeting() + ", " + shell.user().fullName().split(" ")[0];
        add(Ui.pageHeader(hello, shell.today().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.US))
                + "  ·  here is how the venue is doing", schedule, newBooking), BorderLayout.NORTH);
        add(Ui.scroll(body), BorderLayout.CENTER);
        ((javax.swing.JScrollPane) getComponent(1)).getViewport().setBackground(Theme.palette().bg());
    }

    private String greeting() {
        int h = LocalTime.now(shell.ctx().clock()).getHour();
        return h < 12 ? "Good morning" : h < 17 ? "Good afternoon" : "Good evening";
    }

    @Override
    public void refresh() {
        body.removeAll();
        Palette p = Theme.palette();
        LocalDate today = shell.today();
        LocalDate from = today.minusDays(29);
        ReportService r = shell.ctx().reports();
        ReportService.Summary month = r.summary(from, today);
        ReportService.Summary prev = r.summary(from.minusDays(30), from.minusDays(1));
        ReportService.Summary day = r.summary(today, today);

        JPanel kpis = Ui.transparent(new GridLayout(1, 4, 16, 0));
        kpis.add(new KpiCard("Bookings today", String.valueOf(day.bookings()),
                Money.format(day.revenue()) + " collected so far", Icons.TICKET, p.accent(), p.accentSoft()));
        kpis.add(new KpiCard("Revenue · 30 days", Money.format(month.revenue()),
                trend(month.revenue(), prev.revenue()) + " vs previous 30 days", Icons.TREND, p.success(), p.successSoft()));
        kpis.add(new KpiCard("Utilisation · 30 days", String.format("%.0f%%", month.utilisationPercent()),
                "of open court hours booked", Icons.CLOCK, p.info(), p.infoSoft()));
        ReportService.Summary ahead = r.summary(today, today.plusDays(30));
        kpis.add(new KpiCard("Payments due", Money.format(ahead.outstanding()),
                "unpaid upcoming bookings", Icons.WALLET, p.warning(), p.warningSoft()));
        place(kpis, 0, 0, 3, 0);

        List<ReportService.DayRevenue> daily = r.dailyRevenue(from, today);
        AreaChart revenue = new AreaChart(
                daily.stream().map(d -> d.day().format(DateTimeFormatter.ofPattern("d MMM", Locale.US))).toList(),
                daily.stream().mapToDouble(ReportService.DayRevenue::revenue).toArray(), Money::compact);
        place(section("Revenue", "Paid bookings per day, last 30 days", revenue), 0, 1, 2, 300);

        List<BookingView> recent = shell.ctx().bookings().list(from, today.plusDays(7));
        Color3 c = new Color3(p);
        DonutChart mix = new DonutChart(List.of(
                new DonutChart.Slice("Completed", count(recent, BookingStatus.COMPLETED), c.success),
                new DonutChart.Slice("Confirmed", count(recent, BookingStatus.CONFIRMED), c.accent),
                new DonutChart.Slice("Checked in", count(recent, BookingStatus.CHECKED_IN), c.info),
                new DonutChart.Slice("Cancelled", count(recent, BookingStatus.CANCELLED), c.danger)), "bookings");
        place(section("Booking status", "Last 30 days and next 7", mix), 2, 1, 1, 300);

        int[] load = r.hourlyLoad(from, today);
        int[] hours = IntStream.rangeClosed(6, 22).toArray();
        BarChart busy = new BarChart(IntStream.of(hours).mapToObj(h -> String.valueOf(h)).toList(),
                IntStream.of(hours).mapToDouble(h -> load[h]).toArray(), "bookings");
        place(section("Busiest hours", "Bookings that cover each hour of the day", busy), 0, 2, 1, 290);

        ListTableModel<BookingView> model = new ListTableModel<>(
                ListTableModel.col("Customer", String.class, v -> v.customer().fullName()),
                ListTableModel.col("Facility", String.class, v -> v.facility().name()),
                ListTableModel.col("When", String.class, v -> when(v, today)),
                ListTableModel.col("Payment", dev.galib.arenadesk.model.PaymentStatus.class,
                        v -> v.booking().paymentStatus()));
        model.setRows(r.upcoming(today, 6));
        DataTable<BookingView> upcoming = new DataTable<>(model);
        upcoming.setEmptyText("No upcoming bookings this week");
        upcoming.setColumnWidths(150, 140, 170, 100);
        JPanel tableWrap = Ui.transparent(new BorderLayout());
        tableWrap.add(upcoming.getTableHeader(), BorderLayout.NORTH);
        tableWrap.add(upcoming, BorderLayout.CENTER);
        Button all = new Button("View all", Button.Kind.GHOST);
        all.addActionListener(e -> shell.navigate(Page.BOOKINGS));
        place(section("Up next", "Confirmed bookings in the next 7 days", tableWrap, all), 1, 2, 2, 290);

        body.revalidate();
        body.repaint();
    }

    private record Color3(java.awt.Color success, java.awt.Color accent, java.awt.Color info, java.awt.Color danger) {
        Color3(Palette p) {
            this(p.success(), p.accent(), p.info(), p.danger());
        }
    }

    private static String when(BookingView v, LocalDate today) {
        LocalDate d = v.booking().date();
        String day = d.equals(today) ? "Today" : d.equals(today.plusDays(1)) ? "Tomorrow"
                : d.format(DateTimeFormatter.ofPattern("EEE d MMM", Locale.US));
        return day + ", " + v.booking().start();
    }

    private static double count(List<BookingView> list, BookingStatus s) {
        return list.stream().filter(v -> v.booking().status() == s).count();
    }

    private static String trend(double now, double before) {
        if (before == 0) {
            return "—";
        }
        double pct = 100 * (now - before) / before;
        return (pct >= 0 ? "▲ " : "▼ ") + String.format("%.0f%%", Math.abs(pct));
    }

    private static JComponent section(String title, String subtitle, JComponent content, JComponent... actions) {
        Card card = new Card(new BorderLayout(0, 12), 18);
        card.add(Ui.pageHeaderSmall(title, subtitle, actions), BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private void place(JComponent c, int x, int y, int w, int height) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = x;
        g.gridy = y;
        g.gridwidth = w;
        g.fill = GridBagConstraints.BOTH;
        g.weightx = w;
        g.insets = new Insets(y == 0 ? 0 : 16, x == 0 ? 0 : 16, 0, 0);
        if (height > 0) {
            c.setPreferredSize(new java.awt.Dimension(100 * w, height));
        }
        body.add(c, g);
        body.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 2));
    }
}
