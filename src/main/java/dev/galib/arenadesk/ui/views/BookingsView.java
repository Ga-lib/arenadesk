package dev.galib.arenadesk.ui.views;

import dev.galib.arenadesk.model.BookingStatus;
import dev.galib.arenadesk.model.BookingView;
import dev.galib.arenadesk.model.PaymentStatus;
import dev.galib.arenadesk.ui.Shell;
import dev.galib.arenadesk.ui.components.Button;
import dev.galib.arenadesk.ui.components.Card;
import dev.galib.arenadesk.ui.components.DataTable;
import dev.galib.arenadesk.ui.components.FileActions;
import dev.galib.arenadesk.ui.components.Icons;
import dev.galib.arenadesk.ui.components.ListTableModel;
import dev.galib.arenadesk.ui.components.Money;
import dev.galib.arenadesk.ui.components.TextInput;
import dev.galib.arenadesk.ui.components.Ui;
import dev.galib.arenadesk.ui.dialogs.BookingDetailsDialog;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Searchable list of all bookings with quick filters. */
public class BookingsView extends View {
    private enum Range {
        UPCOMING("Next 7 days"), TODAY("Today"), LAST_30("Last 30 days"), ALL("All bookings");

        final String label;

        Range(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private final ListTableModel<BookingView> model = new ListTableModel<>(
            ListTableModel.col("Reference", String.class, v -> v.booking().reference()),
            ListTableModel.col("Customer", String.class, v -> v.customer().fullName()),
            ListTableModel.col("Facility", String.class, v -> v.facility().name()),
            ListTableModel.col("Date", LocalDate.class, v -> v.booking().date()),
            ListTableModel.col("Start", LocalTime.class, v -> v.booking().start()),
            ListTableModel.col("End", LocalTime.class, v -> v.booking().end()),
            ListTableModel.col("Total", Money.class, v -> new Money(v.booking().total())),
            ListTableModel.col("Status", BookingStatus.class, v -> v.booking().status()),
            ListTableModel.col("Payment", PaymentStatus.class, v -> v.booking().paymentStatus()));
    private final DataTable<BookingView> table = new DataTable<>(model);
    private final TextInput search = TextInput.search("Search reference, customer, facility…");
    private final JComboBox<Range> range = new JComboBox<>(Range.values());
    private final JComboBox<String> status = new JComboBox<>(new String[] {"Any status", "Confirmed", "Checked in",
        "Completed", "Cancelled", "Payment due"});
    private final JLabel count = Ui.muted(" ");

    public BookingsView(Shell shell) {
        super(shell);
        Button export = new Button("Export CSV", Button.Kind.SECONDARY, Icons.DOWNLOAD);
        export.addActionListener(e -> FileActions.exportCsv(this, table, "bookings-" + shell.today()));
        Button print = Button.iconOnly(Icons.PRINTER, "Print list");
        print.addActionListener(e -> FileActions.print(this, table, "Bookings"));
        Button add = new Button("New booking", Button.Kind.PRIMARY, Icons.PLUS);
        add.addActionListener(e -> shell.newBooking(null, null, null));
        add(Ui.pageHeader("Bookings", "Double-click a booking to check in, take payment, reschedule or cancel",
                print, export, add), BorderLayout.NORTH);

        Card card = new Card(new BorderLayout(0, 14), 16);
        JPanel filters = Ui.transparent(new BorderLayout());
        filters.add(Ui.row(FlowLayout.LEFT, 8, search, range, status), BorderLayout.WEST);
        filters.add(count, BorderLayout.EAST);
        card.add(filters, BorderLayout.NORTH);
        card.add(Ui.scroll(table), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        table.setColumnWidths(165, 170, 150, 120, 65, 65, 100, 125, 110);
        table.setEmptyText("No bookings match these filters");
        table.onOpen(this::open);
        search.onChange(t -> {
            table.filter(t);
            updateCount();
        });
        range.addActionListener(e -> refresh());
        status.addActionListener(e -> refresh());
        Ui.shortcut(this, "ctrl F", search::requestFocusInWindow);
    }

    private void open(BookingView v) {
        BookingDetailsDialog d = new BookingDetailsDialog(this, shell, v);
        d.setVisible(true);
        if (d.changed()) {
            shell.dataChanged();
        }
    }

    @Override
    public void refresh() {
        LocalDate today = shell.today();
        Range r = (Range) range.getSelectedItem();
        List<BookingView> rows = switch (r) {
            case TODAY -> shell.ctx().bookings().forDay(today);
            case UPCOMING -> shell.ctx().bookings().list(today, today.plusDays(7));
            case LAST_30 -> shell.ctx().bookings().list(today.minusDays(30), today);
            case ALL -> shell.ctx().bookings().list(LocalDate.of(2000, 1, 1), LocalDate.of(2100, 1, 1));
        };
        String s = (String) status.getSelectedItem();
        rows = rows.stream().filter(v -> switch (s) {
            case "Confirmed" -> v.booking().status() == BookingStatus.CONFIRMED;
            case "Checked in" -> v.booking().status() == BookingStatus.CHECKED_IN;
            case "Completed" -> v.booking().status() == BookingStatus.COMPLETED;
            case "Cancelled" -> v.booking().status() == BookingStatus.CANCELLED;
            case "Payment due" -> v.booking().paymentStatus() == PaymentStatus.PENDING
                    && v.booking().status() != BookingStatus.CANCELLED;
            default -> true;
        }).toList();
        if (r == Range.UPCOMING || r == Range.TODAY) {
            rows = rows.stream().sorted((a, b) -> {
                int c = a.booking().date().compareTo(b.booking().date());
                return c != 0 ? c : a.booking().start().compareTo(b.booking().start());
            }).toList();
        }
        model.setRows(rows);
        updateCount();
    }

    private void updateCount() {
        double sum = 0;
        for (int i = 0; i < table.getRowCount(); i++) {
            sum += ((Money) table.getValueAt(i, 6)).amount();
        }
        count.setText(table.getRowCount() + " bookings  ·  " + Money.format(sum));
    }
}
