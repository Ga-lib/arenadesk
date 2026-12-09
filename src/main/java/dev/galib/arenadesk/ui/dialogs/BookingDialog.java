package dev.galib.arenadesk.ui.dialogs;

import dev.galib.arenadesk.model.Booking;
import dev.galib.arenadesk.model.BookingView;
import dev.galib.arenadesk.model.Customer;
import dev.galib.arenadesk.model.Facility;
import dev.galib.arenadesk.model.PaymentMethod;
import dev.galib.arenadesk.service.BookingRequest;
import dev.galib.arenadesk.service.PricingEngine;
import dev.galib.arenadesk.service.ServiceException;
import dev.galib.arenadesk.ui.Shell;
import dev.galib.arenadesk.ui.components.Button;
import dev.galib.arenadesk.ui.components.Card;
import dev.galib.arenadesk.ui.components.DateField;
import dev.galib.arenadesk.ui.components.Icons;
import dev.galib.arenadesk.ui.components.Money;
import dev.galib.arenadesk.ui.components.TextInput;
import dev.galib.arenadesk.ui.components.Ui;
import dev.galib.arenadesk.ui.theme.Palette;
import dev.galib.arenadesk.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Create or reschedule a booking. Shows free start times and a live price breakdown. */
public class BookingDialog extends FormDialog {
    private static final List<Integer> DURATIONS = List.of(30, 60, 90, 120, 150, 180, 240);

    private final Shell shell;
    private final BookingView editing;
    private final JComboBox<Customer> customer = new JComboBox<>();
    private final JComboBox<Facility> facility = new JComboBox<>();
    private final DateField date;
    private final JComboBox<LocalTime> start = new JComboBox<>();
    private final JComboBox<String> duration = new JComboBox<>();
    private final JCheckBox paidNow = new JCheckBox("Payment received now");
    private final JComboBox<PaymentMethod> method = new JComboBox<>(PaymentMethod.values());
    private final TextInput notes = new TextInput("Optional, e.g. needs 2 extra balls");
    private final JLabel baseLbl = new JLabel();
    private final JLabel extrasLbl = new JLabel();
    private final JLabel discountLbl = new JLabel();
    private final JLabel totalLbl = new JLabel();
    private Booking result;

    public BookingDialog(Component owner, Shell shell, BookingView editing, Long facilityId, LocalDate day,
                         LocalTime startTime) {
        this(owner, shell, editing, facilityId, day, startTime, null);
    }

    public BookingDialog(Component owner, Shell shell, BookingView editing, Long facilityId, LocalDate day,
                         LocalTime startTime, Long customerId) {
        super(owner, editing == null ? "New booking" : "Reschedule " + editing.booking().reference(),
                editing == null ? "Pick a customer, facility and time. Busy slots are hidden."
                        : "Change the facility, day or time. The price is recalculated.",
                editing == null ? "Confirm booking" : "Save changes");
        this.shell = shell;
        this.editing = editing;
        LocalDate initialDay = editing != null ? editing.booking().date() : day != null ? day : shell.today();
        date = new DateField(initialDay, shell.today(), false);

        shell.ctx().customers().all().forEach(customer::addItem);
        shell.ctx().facilities().bookable().forEach(facility::addItem);
        DURATIONS.forEach(m -> duration.addItem(m < 60 ? m + " min" : (m % 60 == 0 ? m / 60 + " h" : m / 60 + " h 30 min")));
        duration.setSelectedIndex(1);
        method.setEnabled(false);
        paidNow.setOpaque(false);

        if (editing != null) {
            select(customer, editing.customer().id());
            select(facility, editing.facility().id());
            customer.setEnabled(false);
            int mins = (int) Duration.between(editing.booking().start(), editing.booking().end()).toMinutes();
            if (DURATIONS.contains(mins)) {
                duration.setSelectedIndex(DURATIONS.indexOf(mins));
            }
            notes.setText(editing.booking().notes() == null ? "" : editing.booking().notes());
        } else {
            if (facilityId != null) {
                select(facility, facilityId);
            }
            if (customerId != null) {
                select(customer, customerId);
            }
        }

        Button newCustomer = Button.iconOnly(Icons.PLUS, "Add a new customer");
        newCustomer.addActionListener(e -> {
            CustomerDialog d = new CustomerDialog(this, shell, null);
            d.setVisible(true);
            if (d.result() != null) {
                customer.addItem(d.result());
                customer.setSelectedItem(d.result());
            }
        });
        JPanel customerRow = Ui.transparent(new BorderLayout(6, 0));
        customerRow.add(customer, BorderLayout.CENTER);
        customerRow.add(newCustomer, BorderLayout.EAST);

        Ui.Form form = new Ui.Form()
                .add("Customer", customerRow)
                .add("Facility", facility)
                .add("Date", date)
                .add("Start time", start, 1)
                .add("Duration", duration, 1)
                .add("Payment", paidNow, 1)
                .add("Method", method, 1)
                .add("Notes", notes);

        JPanel body = Ui.transparent(new BorderLayout(20, 0));
        body.add(form.build(), BorderLayout.CENTER);
        body.add(priceCard(), BorderLayout.EAST);

        facility.addActionListener(e -> reloadTimes(startTime));
        date.onChange(d -> reloadTimes(null));
        start.addActionListener(e -> updateQuote());
        duration.addActionListener(e -> updateQuote());
        customer.addActionListener(e -> updateQuote());
        paidNow.addActionListener(e -> method.setEnabled(paidNow.isSelected()));
        reloadTimes(editing != null ? editing.booking().start() : startTime);
        setBody(body, 820);
    }

    private JPanel priceCard() {
        Card card = new Card(new BorderLayout(0, 10), 16);
        card.setPreferredSize(new Dimension(240, 0));
        card.add(Ui.heading("Price"), BorderLayout.NORTH);
        JPanel rows = Ui.transparent(new GridLayout(0, 1, 0, 10));
        for (JLabel l : new JLabel[] {baseLbl, extrasLbl, discountLbl}) {
            l.setFont(Theme.font(Font.PLAIN, 12.5f));
            l.setForeground(Theme.palette().muted());
            rows.add(l);
        }
        JPanel rowsWrap = Ui.transparent(new BorderLayout());
        rowsWrap.add(rows, BorderLayout.NORTH);
        rowsWrap.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 0, 0, 0));
        card.add(rowsWrap, BorderLayout.CENTER);
        JPanel total = Ui.transparent(new GridLayout(2, 1));
        total.add(Ui.muted("Total"));
        totalLbl.setFont(Theme.font(Font.BOLD, 26));
        totalLbl.setForeground(Theme.palette().accent());
        total.add(totalLbl);
        card.add(total, BorderLayout.SOUTH);
        return card;
    }

    private static <T> void select(JComboBox<T> box, long id) {
        for (int i = 0; i < box.getItemCount(); i++) {
            Object o = box.getItemAt(i);
            long oid = o instanceof Facility f ? f.id() : o instanceof Customer c ? c.id() : -1;
            if (oid == id) {
                box.setSelectedIndex(i);
                return;
            }
        }
    }

    private void reloadTimes(LocalTime preferred) {
        Facility f = (Facility) facility.getSelectedItem();
        LocalTime keep = preferred != null ? preferred : (LocalTime) start.getSelectedItem();
        DefaultComboBoxModel<LocalTime> model = new DefaultComboBoxModel<>();
        if (f != null) {
            List<LocalTime> free = shell.ctx().bookings().freeStartTimes(f.id(), date.getDate());
            boolean isToday = date.getDate().equals(shell.today());
            LocalTime now = LocalTime.now(shell.ctx().clock());
            for (LocalTime t : free) {
                if (!isToday || t.isAfter(now)) {
                    model.addElement(t);
                }
            }
            if (editing != null && editing.booking().date().equals(date.getDate())
                    && editing.facility().id() == f.id() && model.getIndexOf(editing.booking().start()) < 0) {
                model.insertElementAt(editing.booking().start(), 0);
            }
        }
        start.setModel(model);
        if (keep != null && model.getIndexOf(keep) >= 0) {
            start.setSelectedItem(keep);
        }
        if (model.getSize() == 0) {
            showError("No free times on this day. Try another date or facility.");
        } else {
            showError(" ");
        }
        updateQuote();
    }

    private BookingRequest request() {
        Facility f = (Facility) facility.getSelectedItem();
        Customer c = (Customer) customer.getSelectedItem();
        LocalTime s = (LocalTime) start.getSelectedItem();
        if (f == null || c == null || s == null) {
            throw new ServiceException("Please choose a customer, facility and start time.");
        }
        LocalTime e = s.plusMinutes(DURATIONS.get(duration.getSelectedIndex()));
        if (e.isBefore(s) || e.equals(LocalTime.MIDNIGHT)) {
            throw new ServiceException("A booking cannot run past midnight.");
        }
        return new BookingRequest(f.id(), c.id(), date.getDate(), s, e, paidNow.isSelected(),
                (PaymentMethod) method.getSelectedItem(), notes.getText());
    }

    private void updateQuote() {
        Palette p = Theme.palette();
        try {
            BookingRequest r = request();
            PricingEngine.Quote q = shell.ctx().bookings().quote(r);
            Facility f = (Facility) facility.getSelectedItem();
            long mins = Duration.between(r.start(), r.end()).toMinutes();
            baseLbl.setText(String.format("%s × %.1f h", Money.format(f.hourlyRate()), mins / 60.0));
            extrasLbl.setText((q.peak() ? "Peak-hour rate applied" : "Off-peak rate")
                    + (q.weekend() ? " · weekend +10%" : ""));
            Customer c = (Customer) customer.getSelectedItem();
            discountLbl.setText(q.discount() > 0
                    ? c.tier() + " member −" + Money.format(q.discount()) : "No member discount");
            totalLbl.setText(Money.format(q.total()));
            primary.setEnabled(true);
        } catch (ServiceException ex) {
            baseLbl.setText("Choose a time to see the price");
            extrasLbl.setText(" ");
            discountLbl.setText(" ");
            totalLbl.setText("—");
            totalLbl.setForeground(p.accent());
            primary.setEnabled(start.getItemCount() > 0);
        }
    }

    @Override
    protected boolean submit() {
        BookingRequest r = request();
        result = editing == null
                ? shell.ctx().bookings().create(r, shell.user())
                : shell.ctx().bookings().reschedule(editing.booking().id(), r);
        return true;
    }

    public Booking result() {
        return result;
    }
}
