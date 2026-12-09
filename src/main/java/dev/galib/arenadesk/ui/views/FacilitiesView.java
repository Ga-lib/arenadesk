package dev.galib.arenadesk.ui.views;

import dev.galib.arenadesk.model.Facility;
import dev.galib.arenadesk.service.ReportService;
import dev.galib.arenadesk.service.ServiceException;
import dev.galib.arenadesk.ui.Shell;
import dev.galib.arenadesk.ui.components.Badge;
import dev.galib.arenadesk.ui.components.Button;
import dev.galib.arenadesk.ui.components.Card;
import dev.galib.arenadesk.ui.components.Icons;
import dev.galib.arenadesk.ui.components.Money;
import dev.galib.arenadesk.ui.components.Toast;
import dev.galib.arenadesk.ui.components.Ui;
import dev.galib.arenadesk.ui.dialogs.FacilityDialog;
import dev.galib.arenadesk.ui.theme.Palette;
import dev.galib.arenadesk.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.time.LocalDate;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.swing.JComponent;
import javax.swing.JPanel;

/** Facilities as cards with this week's utilisation. Admins can add, edit and remove them. */
public class FacilitiesView extends View {
    private final JPanel grid = Ui.transparent(new GridLayout(0, 3, 16, 16));

    public FacilitiesView(Shell shell) {
        super(shell);
        Button add = new Button("New facility", Button.Kind.PRIMARY, Icons.PLUS);
        add.addActionListener(e -> edit(null));
        add.setVisible(shell.user().isAdmin());
        add(Ui.pageHeader("Facilities", shell.user().isAdmin()
                ? "Courts, pools and studios. Inactive facilities are hidden from booking."
                : "Courts, pools and studios (read-only for front-desk staff)", add), BorderLayout.NORTH);
        JPanel wrap = Ui.transparent(new BorderLayout());
        wrap.add(grid, BorderLayout.NORTH);
        javax.swing.JScrollPane sp = Ui.scroll(wrap);
        sp.getViewport().setBackground(Theme.palette().bg());
        add(sp, BorderLayout.CENTER);
    }

    private void edit(Facility f) {
        FacilityDialog d = new FacilityDialog(this, shell, f);
        d.setVisible(true);
        if (d.result() != null) {
            shell.dataChanged();
            Toast.success(this, f == null ? "Facility added" : "Facility updated");
        }
    }

    @Override
    public void refresh() {
        grid.removeAll();
        LocalDate today = shell.today();
        Map<Long, ReportService.FacilityStats> stats = shell.ctx().reports().byFacility(today.minusDays(6), today)
                .stream().collect(Collectors.toMap(s -> s.facility().id(), Function.identity()));
        Color[] series = Theme.palette().series();
        int i = 0;
        for (Facility f : shell.ctx().facilities().all()) {
            grid.add(card(f, stats.get(f.id()), series[i++ % series.length]));
        }
        grid.revalidate();
        grid.repaint();
    }

    private JComponent card(Facility f, ReportService.FacilityStats s, Color tone) {
        Palette p = Theme.palette();
        Card card = new Card(new BorderLayout(0, 14), 18);
        JComponent banner = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Palette.alpha(tone, f.active() ? 40 : 18));
                g2.fillRoundRect(0, 0, 46, 46, 14, 14);
                Icons.of(Icons.BUILDING, 22, () -> f.active() ? tone : p.muted()).paintIcon(this, g2, 12, 12);
                g2.dispose();
            }
        };
        banner.setPreferredSize(new Dimension(46, 46));
        JPanel head = Ui.transparent(new BorderLayout(12, 0));
        head.add(banner, BorderLayout.WEST);
        JPanel names = Ui.transparent(new GridLayout(2, 1));
        names.add(Ui.label(f.name(), Font.BOLD, 15, null));
        names.add(Ui.muted(f.type()));
        head.add(names, BorderLayout.CENTER);
        head.add(new Badge(f.active() ? "Active" : "Maintenance", f.active() ? Badge.Tone.SUCCESS : Badge.Tone.NEUTRAL),
                BorderLayout.EAST);
        card.add(head, BorderLayout.NORTH);

        JPanel facts = Ui.transparent(new GridLayout(1, 3, 8, 0));
        facts.add(fact("Rate", Money.format(f.hourlyRate()) + "/h"));
        facts.add(fact("Capacity", f.capacity() + " people"));
        facts.add(fact("Hours", f.opensAt() + "–" + f.closesAt()));
        JPanel middle = Ui.transparent(new BorderLayout(0, 12));
        middle.add(facts, BorderLayout.NORTH);
        double util = s == null ? 0 : s.utilisationPercent();
        middle.add(utilBar(util, s == null ? 0 : s.bookings()), BorderLayout.SOUTH);
        card.add(middle, BorderLayout.CENTER);

        if (shell.user().isAdmin()) {
            Button edit = new Button("Edit", Button.Kind.SECONDARY, Icons.EDIT);
            edit.addActionListener(e -> edit(f));
            Button del = Button.iconOnly(Icons.TRASH, "Delete facility");
            del.addActionListener(e -> {
                if (Ui.confirm(this, "Delete facility", "Delete " + f.name() + "?")) {
                    try {
                        shell.ctx().facilities().delete(f.id());
                        shell.dataChanged();
                        Toast.success(this, "Facility deleted");
                    } catch (ServiceException ex) {
                        Ui.error(this, ex.getMessage());
                    }
                }
            });
            Button book = new Button("Book", Button.Kind.GHOST, Icons.PLUS);
            book.setEnabled(f.active());
            book.addActionListener(e -> shell.newBooking(f.id(), null, null, null));
            card.add(Ui.row(FlowLayout.RIGHT, 6, book, del, edit), BorderLayout.SOUTH);
        } else if (f.active()) {
            Button book = new Button("Book this facility", Button.Kind.SECONDARY, Icons.PLUS);
            book.addActionListener(e -> shell.newBooking(f.id(), null, null, null));
            card.add(Ui.row(FlowLayout.RIGHT, 6, book), BorderLayout.SOUTH);
        }
        return card;
    }

    private static JComponent fact(String label, String value) {
        JPanel p = Ui.transparent(new GridLayout(2, 1, 0, 1));
        p.add(Ui.label(label.toUpperCase(), Font.BOLD, 10.5f, Theme.palette().muted()));
        p.add(Ui.label(value, Font.BOLD, 13, null));
        return p;
    }

    private static JComponent utilBar(double pct, int bookings) {
        JPanel p = Ui.transparent(new BorderLayout(0, 6));
        JPanel labels = Ui.transparent(new BorderLayout());
        labels.add(Ui.muted("Utilisation · last 7 days"), BorderLayout.WEST);
        labels.add(Ui.label(String.format("%.0f%%  ·  %d bookings", pct, bookings), Font.BOLD, 12, null),
                BorderLayout.EAST);
        p.add(labels, BorderLayout.NORTH);
        JComponent bar = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Palette pl = Theme.palette();
                g2.setColor(pl.dark() ? pl.surfaceAlt() : pl.bg());
                g2.fillRoundRect(0, 0, getWidth(), 8, 8, 8);
                g2.setColor(pct >= 50 ? pl.success() : pct >= 20 ? pl.accent() : pl.warning());
                g2.fillRoundRect(0, 0, (int) (getWidth() * Math.min(100, pct) / 100), 8, 8, 8);
                g2.dispose();
            }
        };
        bar.setPreferredSize(new Dimension(10, 8));
        p.add(bar, BorderLayout.CENTER);
        return p;
    }
}
