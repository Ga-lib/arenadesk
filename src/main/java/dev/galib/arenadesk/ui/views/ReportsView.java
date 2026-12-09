package dev.galib.arenadesk.ui.views;

import dev.galib.arenadesk.service.ReportService;
import dev.galib.arenadesk.ui.Shell;
import dev.galib.arenadesk.ui.components.AreaChart;
import dev.galib.arenadesk.ui.components.Button;
import dev.galib.arenadesk.ui.components.Card;
import dev.galib.arenadesk.ui.components.DataTable;
import dev.galib.arenadesk.ui.components.FileActions;
import dev.galib.arenadesk.ui.components.Icons;
import dev.galib.arenadesk.ui.components.KpiCard;
import dev.galib.arenadesk.ui.components.ListTableModel;
import dev.galib.arenadesk.ui.components.Money;
import dev.galib.arenadesk.ui.components.Percent;
import dev.galib.arenadesk.ui.components.Ui;
import dev.galib.arenadesk.ui.theme.Palette;
import dev.galib.arenadesk.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import javax.swing.JComboBox;
import javax.swing.JPanel;

/** Admin reports: totals for a period, revenue trend and performance per facility. */
public class ReportsView extends View {
    private enum Period {
        LAST_7("Last 7 days", 7), LAST_30("Last 30 days", 30), LAST_90("Last 90 days", 90);

        final String label;
        final int days;

        Period(String label, int days) {
            this.label = label;
            this.days = days;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private final JComboBox<Period> period = new JComboBox<>(Period.values());
    private final JPanel kpis = Ui.transparent(new GridLayout(1, 4, 16, 0));
    private final JPanel chartHolder = Ui.transparent(new BorderLayout());
    private final ListTableModel<ReportService.FacilityStats> model = new ListTableModel<>(
            ListTableModel.col("Facility", String.class, s -> s.facility().name()),
            ListTableModel.col("Type", String.class, s -> s.facility().type()),
            ListTableModel.col("Bookings", Integer.class, ReportService.FacilityStats::bookings),
            ListTableModel.col("Hours booked", Double.class, s -> Math.round(s.hours() * 10) / 10.0),
            ListTableModel.col("Revenue", Money.class, s -> new Money(s.revenue())),
            ListTableModel.col("Utilisation", Percent.class, s -> new Percent(s.utilisationPercent())));
    private final DataTable<ReportService.FacilityStats> table = new DataTable<>(model);

    public ReportsView(Shell shell) {
        super(shell);
        period.setSelectedItem(Period.LAST_30);
        period.addActionListener(e -> refresh());
        Button export = new Button("Export CSV", Button.Kind.SECONDARY, Icons.DOWNLOAD);
        export.addActionListener(e -> FileActions.exportCsv(this, table, "facility-report-" + shell.today()));
        Button print = new Button("Print / PDF", Button.Kind.SECONDARY, Icons.PRINTER);
        print.addActionListener(e -> FileActions.print(this, table, "Facility performance · " + period.getSelectedItem()));
        add(Ui.pageHeader("Reports", "Revenue counts paid bookings only; cancelled bookings are excluded",
                period, print, export), BorderLayout.NORTH);

        Card chart = new Card(new BorderLayout(0, 12), 18);
        chart.add(Ui.pageHeaderSmall("Revenue trend", "Paid revenue per day"), BorderLayout.NORTH);
        chart.add(chartHolder, BorderLayout.CENTER);
        chart.setPreferredSize(new Dimension(100, 290));

        Card perf = new Card(new BorderLayout(0, 12), 18);
        perf.add(Ui.pageHeaderSmall("Facility performance", "Sorted by revenue. Utilisation = booked hours ÷ open hours"),
                BorderLayout.NORTH);
        JPanel t = Ui.transparent(new BorderLayout());
        t.add(table.getTableHeader(), BorderLayout.NORTH);
        t.add(table, BorderLayout.CENTER);
        perf.add(t, BorderLayout.CENTER);
        table.setColumnWidths(170, 130, 90, 110, 110, 230);

        JPanel body = Ui.transparent(new BorderLayout(0, 16));
        body.add(kpis, BorderLayout.NORTH);
        JPanel lower = Ui.transparent(new BorderLayout(0, 16));
        lower.add(chart, BorderLayout.NORTH);
        lower.add(perf, BorderLayout.CENTER);
        body.add(lower, BorderLayout.CENTER);
        javax.swing.JScrollPane sp = Ui.scroll(body);
        sp.getViewport().setBackground(Theme.palette().bg());
        add(sp, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        Palette p = Theme.palette();
        Period per = (Period) period.getSelectedItem();
        LocalDate to = shell.today();
        LocalDate from = to.minusDays(per.days - 1L);
        ReportService r = shell.ctx().reports();
        ReportService.Summary s = r.summary(from, to);
        double avg = s.bookings() == 0 ? 0 : s.revenue() / s.bookings();
        kpis.removeAll();
        kpis.add(new KpiCard("Revenue", Money.format(s.revenue()), per.label, Icons.TREND, p.success(), p.successSoft()));
        kpis.add(new KpiCard("Bookings", String.valueOf(s.bookings()), s.cancelled() + " cancelled", Icons.TICKET,
                p.accent(), p.accentSoft()));
        kpis.add(new KpiCard("Average booking", Money.format(avg), "revenue ÷ bookings", Icons.WALLET, p.info(),
                p.infoSoft()));
        kpis.add(new KpiCard("New customers", String.valueOf(s.newCustomers()), "joined in this period", Icons.USERS,
                p.warning(), p.warningSoft()));
        List<ReportService.DayRevenue> daily = r.dailyRevenue(from, to);
        chartHolder.removeAll();
        chartHolder.add(new AreaChart(
                daily.stream().map(d -> d.day().format(DateTimeFormatter.ofPattern("d MMM", Locale.US))).toList(),
                daily.stream().mapToDouble(ReportService.DayRevenue::revenue).toArray(), Money::compact));
        model.setRows(r.byFacility(from, to));
        revalidate();
        repaint();
    }
}
