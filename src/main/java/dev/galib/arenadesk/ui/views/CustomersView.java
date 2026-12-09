package dev.galib.arenadesk.ui.views;

import dev.galib.arenadesk.model.BookingStatus;
import dev.galib.arenadesk.model.BookingView;
import dev.galib.arenadesk.model.Customer;
import dev.galib.arenadesk.model.MembershipTier;
import dev.galib.arenadesk.model.PaymentStatus;
import dev.galib.arenadesk.service.ServiceException;
import dev.galib.arenadesk.ui.Shell;
import dev.galib.arenadesk.ui.components.Avatar;
import dev.galib.arenadesk.ui.components.Button;
import dev.galib.arenadesk.ui.components.Card;
import dev.galib.arenadesk.ui.components.DataTable;
import dev.galib.arenadesk.ui.components.FileActions;
import dev.galib.arenadesk.ui.components.Icons;
import dev.galib.arenadesk.ui.components.ListTableModel;
import dev.galib.arenadesk.ui.components.Money;
import dev.galib.arenadesk.ui.components.TextInput;
import dev.galib.arenadesk.ui.components.Toast;
import dev.galib.arenadesk.ui.components.Ui;
import dev.galib.arenadesk.ui.dialogs.CustomerDialog;
import dev.galib.arenadesk.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.swing.JPanel;

/** Customer list with a profile panel: lifetime value, favourite facility and booking history. */
public class CustomersView extends View {
    private record Row(Customer customer, int bookings, double spent, LocalDate last) {
    }

    private final ListTableModel<Row> model = new ListTableModel<>(
            ListTableModel.col("Name", String.class, r -> r.customer().fullName()),
            ListTableModel.col("Phone", String.class, r -> r.customer().phone()),
            ListTableModel.col("Tier", MembershipTier.class, r -> r.customer().tier()),
            ListTableModel.col("Bookings", Integer.class, Row::bookings),
            ListTableModel.col("Spent", Money.class, r -> new Money(r.spent())),
            ListTableModel.col("Last visit", LocalDate.class, Row::last));
    private final DataTable<Row> table = new DataTable<>(model);
    private final TextInput search = TextInput.search("Search name, phone or email…");
    private final JPanel profile = Ui.transparent(new BorderLayout());

    public CustomersView(Shell shell) {
        super(shell);
        Button export = new Button("Export CSV", Button.Kind.SECONDARY, Icons.DOWNLOAD);
        export.addActionListener(e -> FileActions.exportCsv(this, table, "customers-" + shell.today()));
        Button add = new Button("New customer", Button.Kind.PRIMARY, Icons.PLUS);
        add.addActionListener(e -> edit(null));
        add(Ui.pageHeader("Customers", "Members get 5–15% off every booking, depending on their tier", export, add),
                BorderLayout.NORTH);

        Card list = new Card(new BorderLayout(0, 14), 16);
        list.add(Ui.row(FlowLayout.LEFT, 0, search), BorderLayout.NORTH);
        list.add(Ui.scroll(table), BorderLayout.CENTER);
        table.setColumnWidths(190, 170, 100, 90, 110, 150);
        table.setEmptyText("No customers found");
        table.onOpen(r -> edit(r.customer()));
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showProfile(table.selected());
            }
        });
        search.onChange(table::filter);

        Card side = new Card(new BorderLayout(), 18);
        side.setPreferredSize(new Dimension(380, 0));
        side.add(profile);
        JPanel body = Ui.transparent(new BorderLayout(16, 0));
        body.add(list, BorderLayout.CENTER);
        body.add(side, BorderLayout.EAST);
        add(body, BorderLayout.CENTER);
    }

    private void edit(Customer c) {
        CustomerDialog d = new CustomerDialog(this, shell, c);
        d.setVisible(true);
        if (d.result() != null) {
            refresh();
            Toast.success(this, c == null ? "Customer added" : "Customer updated");
        }
    }

    @Override
    public void refresh() {
        Map<Long, List<BookingView>> history = shell.ctx().bookings()
                .list(LocalDate.of(2000, 1, 1), LocalDate.of(2100, 1, 1)).stream()
                .filter(v -> v.booking().status() != BookingStatus.CANCELLED)
                .collect(Collectors.groupingBy(v -> v.customer().id()));
        List<Row> rows = shell.ctx().customers().all().stream().map(c -> {
            List<BookingView> h = history.getOrDefault(c.id(), List.of());
            double spent = h.stream().filter(v -> v.booking().paymentStatus() == PaymentStatus.PAID)
                    .mapToDouble(v -> v.booking().total()).sum();
            LocalDate last = h.stream().map(v -> v.booking().date()).filter(d -> !d.isAfter(shell.today()))
                    .max(LocalDate::compareTo).orElse(null);
            return new Row(c, h.size(), spent, last);
        }).toList();
        model.setRows(rows);
        if (table.getRowCount() > 0) {
            table.setRowSelectionInterval(0, 0);
        } else {
            showProfile(null);
        }
    }

    private void showProfile(Row r) {
        profile.removeAll();
        if (r == null) {
            profile.add(Ui.muted("Select a customer to see their profile."), BorderLayout.NORTH);
            profile.revalidate();
            profile.repaint();
            return;
        }
        Customer c = r.customer();
        JPanel head = Ui.transparent(new BorderLayout(12, 0));
        head.add(new Avatar(c.fullName(), 52), BorderLayout.WEST);
        JPanel names = Ui.transparent(new GridLayout(2, 1));
        names.add(Ui.label(c.fullName(), Font.BOLD, 17, null));
        names.add(Ui.muted(c.tier() + " member since " + c.joinedOn().format(java.time.format.DateTimeFormatter.ofPattern("MMM yyyy", java.util.Locale.US))));
        head.add(names, BorderLayout.CENTER);

        JPanel stats = Ui.transparent(new GridLayout(1, 3, 10, 0));
        stats.add(stat("Bookings", String.valueOf(r.bookings())));
        stats.add(stat("Spent", Money.compact(r.spent())));
        stats.add(stat("Discount", c.tier().discountPercent() + "%"));

        List<BookingView> mine = shell.ctx().bookings().history(c.id());
        String favourite = mine.stream().collect(Collectors.groupingBy(v -> v.facility().name(), Collectors.counting()))
                .entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse("—");

        JPanel info = Ui.transparent(new GridLayout(0, 1, 0, 6));
        info.add(Ui.label("Phone  ·  " + c.phone(), Font.PLAIN, 12.5f, null));
        info.add(Ui.label("Email  ·  " + (c.email() == null ? "—" : c.email()), Font.PLAIN, 12.5f, null));
        info.add(Ui.label("Favourite  ·  " + favourite, Font.PLAIN, 12.5f, null));

        ListTableModel<BookingView> hm = new ListTableModel<>(
                ListTableModel.col("Date", String.class, v -> v.booking().date().format(
                        java.time.format.DateTimeFormatter.ofPattern("d MMM", java.util.Locale.US))),
                ListTableModel.col("Facility", String.class, v -> v.facility().name()),
                ListTableModel.col("Status", BookingStatus.class, v -> v.booking().status()));
        hm.setRows(mine.stream().limit(12).toList());
        DataTable<BookingView> ht = new DataTable<>(hm);
        ht.setEmptyText("No bookings yet");
        ht.setColumnWidths(70, 140, 120);

        Button bookNow = new Button("Book for " + c.fullName().split(" ")[0], Button.Kind.PRIMARY, Icons.PLUS);
        bookNow.addActionListener(e -> shell.newBooking(null, null, null, c.id()));
        Button delete = Button.iconOnly(Icons.TRASH, "Delete customer");
        delete.addActionListener(e -> {
            if (Ui.confirm(this, "Delete customer", "Delete " + c.fullName() + "? This cannot be undone.")) {
                try {
                    shell.ctx().customers().delete(c.id());
                    refresh();
                    Toast.success(this, "Customer deleted");
                } catch (ServiceException ex) {
                    Ui.error(this, ex.getMessage());
                }
            }
        });
        Button editBtn = Button.iconOnly(Icons.EDIT, "Edit customer");
        editBtn.addActionListener(e -> edit(c));

        JPanel top = Ui.transparent(new GridLayout(0, 1, 0, 16));
        JPanel headRow = Ui.transparent(new BorderLayout());
        headRow.add(head, BorderLayout.CENTER);
        headRow.add(Ui.row(FlowLayout.RIGHT, 2, editBtn, delete), BorderLayout.EAST);
        top.add(headRow);
        top.add(stats);
        top.add(info);
        JPanel histWrap = Ui.transparent(new BorderLayout(0, 8));
        histWrap.add(Ui.heading("Recent bookings"), BorderLayout.NORTH);
        histWrap.add(Ui.scroll(ht), BorderLayout.CENTER);
        histWrap.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 12, 0));
        profile.add(top, BorderLayout.NORTH);
        profile.add(histWrap, BorderLayout.CENTER);
        profile.add(bookNow, BorderLayout.SOUTH);
        profile.revalidate();
        profile.repaint();
    }

    private static JPanel stat(String label, String value) {
        JPanel p = new JPanel(new GridLayout(2, 1)) {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.palette().dark() ? Theme.palette().surfaceAlt() : Theme.palette().bg());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 12, 8, 12));
        p.add(Ui.label(value, Font.BOLD, 16, null));
        p.add(Ui.label(label, Font.PLAIN, 11.5f, Theme.palette().muted()));
        return p;
    }
}
