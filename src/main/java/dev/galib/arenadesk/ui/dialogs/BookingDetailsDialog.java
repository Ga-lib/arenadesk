package dev.galib.arenadesk.ui.dialogs;

import dev.galib.arenadesk.model.Booking;
import dev.galib.arenadesk.model.BookingStatus;
import dev.galib.arenadesk.model.BookingView;
import dev.galib.arenadesk.model.PaymentMethod;
import dev.galib.arenadesk.model.PaymentStatus;
import dev.galib.arenadesk.service.ServiceException;
import dev.galib.arenadesk.ui.Shell;
import dev.galib.arenadesk.ui.components.Avatar;
import dev.galib.arenadesk.ui.components.Badge;
import dev.galib.arenadesk.ui.components.Button;
import dev.galib.arenadesk.ui.components.Icons;
import dev.galib.arenadesk.ui.components.Money;
import dev.galib.arenadesk.ui.components.Toast;
import dev.galib.arenadesk.ui.components.Ui;
import dev.galib.arenadesk.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** Shows one booking and the actions that are allowed in its current state. */
public class BookingDetailsDialog extends JDialog {
    private final Shell shell;
    private final Component owner;
    private BookingView view;
    private boolean changed;

    public BookingDetailsDialog(Component owner, Shell shell, BookingView view) {
        super(SwingUtilities.getWindowAncestor(owner), "Booking " + view.booking().reference(),
                ModalityType.APPLICATION_MODAL);
        this.shell = shell;
        this.owner = owner;
        this.view = view;
        build();
        Ui.shortcut((JPanel) getContentPane(), "ESCAPE", this::dispose);
    }

    public boolean changed() {
        return changed;
    }

    private void build() {
        Booking b = view.booking();
        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(Theme.palette().surface());
        root.setBorder(BorderFactory.createEmptyBorder(22, 26, 20, 26));

        JPanel head = Ui.transparent(new BorderLayout(12, 0));
        head.add(new Avatar(view.customer().fullName(), 46), BorderLayout.WEST);
        JPanel who = Ui.transparent(new GridLayout(2, 1));
        who.add(Ui.label(view.customer().fullName(), Font.BOLD, 18, null));
        who.add(Ui.muted(view.customer().phone() + "  ·  " + view.customer().tier() + " member"));
        head.add(who, BorderLayout.CENTER);
        head.add(Ui.row(FlowLayout.RIGHT, 6, new Badge(b.status().label(), Badge.toneOf(b.status())),
                new Badge(b.paymentStatus().label(), Badge.toneOf(b.paymentStatus()))), BorderLayout.EAST);
        root.add(head, BorderLayout.NORTH);

        JPanel facts = Ui.transparent(new GridLayout(0, 2, 24, 12));
        fact(facts, "Reference", b.reference());
        fact(facts, "Facility", view.facility().name() + " · " + view.facility().type());
        fact(facts, "Date", b.date().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.US)));
        fact(facts, "Time", b.start() + " – " + b.end() + String.format("  (%.1f h)", b.hours()));
        fact(facts, "Price", Money.format(b.basePrice()) + (b.discount() > 0 ? "  −" + Money.format(b.discount()) : ""));
        fact(facts, "Total", Money.format(b.total()) + (b.paymentMethod() == null ? "" : "  · " + b.paymentMethod()));
        if (b.notes() != null) {
            fact(facts, "Notes", b.notes());
        }
        root.add(facts, BorderLayout.CENTER);

        JPanel actions = Ui.transparent(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        Button receipt = new Button("Receipt", Button.Kind.GHOST, Icons.PRINTER);
        receipt.addActionListener(e -> {
            try {
                ReceiptPrinter.print(view, shell.ctx().config().venueName());
            } catch (java.awt.print.PrinterException ex) {
                Ui.error(this, "Printing failed: " + ex.getMessage());
            }
        });
        actions.add(receipt);
        if (b.status() == BookingStatus.CONFIRMED || b.status() == BookingStatus.CHECKED_IN) {
            Button cancel = new Button("Cancel booking", Button.Kind.DANGER, Icons.X);
            cancel.addActionListener(e -> {
                String refund = b.paymentStatus() == PaymentStatus.PAID ? " The payment will be marked as refunded." : "";
                if (Ui.confirm(this, "Cancel booking", "Cancel " + b.reference() + "?" + refund)) {
                    run(() -> shell.ctx().bookings().cancel(b.id()), "Booking cancelled");
                }
            });
            actions.add(cancel);
        }
        if (b.status() == BookingStatus.CONFIRMED) {
            Button reschedule = new Button("Reschedule", Button.Kind.SECONDARY, Icons.EDIT);
            reschedule.addActionListener(e -> {
                BookingDialog d = new BookingDialog(this, shell, view, null, null, null);
                d.setVisible(true);
                if (d.result() != null) {
                    changed = true;
                    Toast.success(owner, "Booking moved to " + d.result().date() + " " + d.result().start());
                    dispose();
                }
            });
            actions.add(reschedule);
        }
        if (b.paymentStatus() == PaymentStatus.PENDING && b.status() != BookingStatus.CANCELLED) {
            Button pay = new Button("Take payment", Button.Kind.SECONDARY, Icons.WALLET);
            pay.addActionListener(e -> {
                Object m = JOptionPane.showInputDialog(this, "Payment of " + Money.format(b.total()) + " received by:",
                        "Take payment", JOptionPane.PLAIN_MESSAGE, null, PaymentMethod.values(), PaymentMethod.CASH);
                if (m != null) {
                    run(() -> shell.ctx().bookings().markPaid(b.id(), (PaymentMethod) m), "Payment recorded");
                }
            });
            actions.add(pay);
        }
        if (b.status() == BookingStatus.CONFIRMED && b.date().equals(shell.today())) {
            Button checkIn = new Button("Check in", Button.Kind.PRIMARY, Icons.CHECK);
            checkIn.addActionListener(e -> run(() -> shell.ctx().bookings().checkIn(b.id()), "Customer checked in"));
            actions.add(checkIn);
        }
        if (b.status() == BookingStatus.CHECKED_IN) {
            Button done = new Button("Complete", Button.Kind.PRIMARY, Icons.CHECK);
            done.addActionListener(e -> run(() -> shell.ctx().bookings().complete(b.id()), "Booking completed"));
            actions.add(done);
        }
        root.add(actions, BorderLayout.SOUTH);
        setContentPane(root);
        pack();
        setSize(Math.max(640, getWidth()), getHeight());
        setLocationRelativeTo(getOwner());
    }

    private void run(Supplier<Booking> action, String message) {
        try {
            Booking updated = action.get();
            view = new BookingView(updated, view.facility(), view.customer());
            changed = true;
            Toast.success(owner, message);
            dispose();
        } catch (ServiceException ex) {
            Ui.error(this, ex.getMessage());
        }
    }

    private static void fact(JPanel p, String label, String value) {
        JPanel cell = Ui.transparent(new GridLayout(2, 1, 0, 2));
        cell.add(Ui.label(label.toUpperCase(Locale.ROOT), Font.BOLD, 10.5f, Theme.palette().muted()));
        cell.add(Ui.label(value, Font.PLAIN, 13.5f, null));
        p.add(cell);
    }
}
