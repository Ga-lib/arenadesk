package dev.galib.arenadesk.ui.views;

import dev.galib.arenadesk.model.BookingStatus;
import dev.galib.arenadesk.model.BookingView;
import dev.galib.arenadesk.model.Facility;
import dev.galib.arenadesk.model.PaymentStatus;
import dev.galib.arenadesk.ui.Shell;
import dev.galib.arenadesk.ui.components.Badge;
import dev.galib.arenadesk.ui.components.Button;
import dev.galib.arenadesk.ui.components.Card;
import dev.galib.arenadesk.ui.components.DateField;
import dev.galib.arenadesk.ui.components.Icons;
import dev.galib.arenadesk.ui.components.Money;
import dev.galib.arenadesk.ui.components.Ui;
import dev.galib.arenadesk.ui.dialogs.BookingDetailsDialog;
import dev.galib.arenadesk.ui.theme.Palette;
import dev.galib.arenadesk.ui.theme.Theme;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.ToolTipManager;

/** Day planner: one row per facility, one column per hour. Click a free slot to book it. */
public class ScheduleView extends View {
    private static final int FIRST_HOUR = 6;
    private static final int LAST_HOUR = 23;
    private final DateField date;
    private final Grid grid = new Grid();
    private final javax.swing.JLabel summary = Ui.muted(" ");

    public ScheduleView(Shell shell) {
        super(shell);
        date = new DateField(shell.today(), shell.today(), true);
        date.onChange(d -> refresh());
        Button add = new Button("New booking", Button.Kind.PRIMARY, Icons.PLUS);
        add.addActionListener(e -> shell.newBooking(null, date.getDate(), null));
        add(Ui.pageHeader("Schedule", "Click an empty slot to book it, or a booking to manage it", date, add),
                BorderLayout.NORTH);

        Card card = new Card(new BorderLayout(0, 12), 16);
        JPanel top = Ui.transparent(new BorderLayout());
        top.add(summary, BorderLayout.WEST);
        top.add(legend(), BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);
        card.add(Ui.scroll(grid), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);
        ToolTipManager.sharedInstance().registerComponent(grid);
    }

    /** Jumps to a day (used by the screenshot tool). */
    public void showDate(LocalDate d) {
        date.setDate(d);
    }

    private static JComponent legend() {
        JPanel p = Ui.row(FlowLayout.RIGHT, 6);
        p.add(new Badge("Confirmed", Badge.Tone.ACCENT));
        p.add(new Badge("Checked in", Badge.Tone.INFO));
        p.add(new Badge("Completed", Badge.Tone.SUCCESS));
        p.add(new Badge("Payment due", Badge.Tone.WARNING));
        return p;
    }

    @Override
    public void refresh() {
        List<Facility> facilities = shell.ctx().facilities().all();
        List<BookingView> day = shell.ctx().bookings().forDay(date.getDate()).stream()
                .filter(v -> v.booking().status() != BookingStatus.CANCELLED).toList();
        grid.setData(facilities, day);
        double booked = day.stream().mapToDouble(v -> v.booking().hours()).sum();
        double revenue = day.stream().mapToDouble(v -> v.booking().total()).sum();
        summary.setText(day.size() + " bookings  ·  " + String.format("%.1f", booked) + " court hours  ·  "
                + Money.format(revenue) + " booked value");
    }

    /** The custom-painted timeline. */
    private final class Grid extends JComponent implements javax.swing.Scrollable {
        private static final int LABEL_W = 190;
        private static final int HEADER_H = 34;
        private static final int ROW_H = 58;
        private List<Facility> facilities = List.of();
        private List<BookingView> bookings = List.of();
        private final List<Block> blocks = new ArrayList<>();
        private Point hover;

        private record Block(Shape shape, BookingView view) {
        }

        private record Point(int row, LocalTime time, BookingView booking) {
        }

        Grid() {
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            MouseAdapter m = new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    hover = pointAt(e.getX(), e.getY());
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = null;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    Point pt = pointAt(e.getX(), e.getY());
                    if (pt == null) {
                        return;
                    }
                    if (pt.booking() != null) {
                        BookingDetailsDialog d = new BookingDetailsDialog(ScheduleView.this, shell, pt.booking());
                        d.setVisible(true);
                        if (d.changed()) {
                            shell.dataChanged();
                        }
                    } else if (pt.time() != null && facilities.get(pt.row()).active()) {
                        shell.newBooking(facilities.get(pt.row()).id(), date.getDate(), pt.time());
                    }
                }
            };
            addMouseListener(m);
            addMouseMotionListener(m);
        }

        private static final int MIN_WIDTH = LABEL_W + (LAST_HOUR - FIRST_HOUR) * 52;

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle r, int orientation, int direction) {
            return 20;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle r, int orientation, int direction) {
            return 200;
        }

        /** Stretch to the available width, and only scroll sideways on small windows. */
        @Override
        public boolean getScrollableTracksViewportWidth() {
            return getParent() instanceof javax.swing.JViewport vp && vp.getWidth() >= MIN_WIDTH;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }

        void setData(List<Facility> f, List<BookingView> b) {
            facilities = f;
            bookings = b;
            setPreferredSize(new Dimension(MIN_WIDTH, HEADER_H + f.size() * ROW_H + 2));
            revalidate();
            repaint();
        }

        private double hourWidth() {
            return (getWidth() - LABEL_W - 8) / (double) (LAST_HOUR - FIRST_HOUR);
        }

        private double xOf(LocalTime t) {
            double hours = t.getHour() + t.getMinute() / 60.0 - FIRST_HOUR;
            return LABEL_W + hours * hourWidth();
        }

        private Point pointAt(int x, int y) {
            int row = (y - HEADER_H) / ROW_H;
            if (y < HEADER_H || row < 0 || row >= facilities.size() || x < LABEL_W) {
                return null;
            }
            for (Block b : blocks) {
                if (b.shape().contains(x, y)) {
                    return new Point(row, null, b.view());
                }
            }
            double hours = (x - LABEL_W) / hourWidth();
            int halfHours = (int) Math.floor(hours * 2);
            LocalTime t = LocalTime.of(FIRST_HOUR, 0).plusMinutes(30L * halfHours);
            Facility f = facilities.get(row);
            boolean outside = halfHours < 0 || halfHours >= (LAST_HOUR - FIRST_HOUR) * 2;
            if (outside || t.isBefore(f.opensAt()) || t.plusMinutes(30).isAfter(f.closesAt())) {
                return new Point(row, null, null);
            }
            return new Point(row, t, null);
        }

        @Override
        public String getToolTipText(MouseEvent e) {
            Point pt = pointAt(e.getX(), e.getY());
            if (pt == null) {
                return null;
            }
            if (pt.booking() != null) {
                var b = pt.booking().booking();
                return "<html><b>" + pt.booking().customer().fullName() + "</b><br>" + b.start() + " – " + b.end()
                        + " · " + Money.format(b.total()) + "<br>" + b.status().label() + " · "
                        + b.paymentStatus().label() + "<br><i>" + b.reference() + "</i></html>";
            }
            if (pt.time() != null) {
                return "Book " + facilities.get(pt.row()).name() + " at " + pt.time();
            }
            return facilities.get(pt.row()).active() ? "Closed at this time" : "Inactive (maintenance)";
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Palette p = Theme.palette();
            g2.setColor(p.surface());
            g2.fillRect(0, 0, getWidth(), getHeight());
            double hw = hourWidth();

            // hour header
            g2.setFont(Theme.font(Font.BOLD, 11));
            FontMetrics fm = g2.getFontMetrics();
            for (int h = FIRST_HOUR; h <= LAST_HOUR; h++) {
                int x = (int) (LABEL_W + (h - FIRST_HOUR) * hw);
                g2.setColor(p.muted());
                String t = String.format("%02d:00", h);
                if (h < LAST_HOUR) {
                    g2.drawString(t, x + 6, 22);
                }
                g2.setColor(p.border());
                g2.drawLine(x, HEADER_H - 6, x, HEADER_H + facilities.size() * ROW_H);
            }

            blocks.clear();
            for (int r = 0; r < facilities.size(); r++) {
                Facility f = facilities.get(r);
                int y = HEADER_H + r * ROW_H;
                g2.setColor(p.border());
                g2.drawLine(0, y, getWidth(), y);
                // closed hours
                g2.setColor(p.dark() ? p.bg() : p.surfaceAlt());
                int open = (int) xOf(f.opensAt().isBefore(LocalTime.of(FIRST_HOUR, 0)) ? LocalTime.of(FIRST_HOUR, 0) : f.opensAt());
                int close = (int) xOf(f.closesAt());
                g2.fillRect(LABEL_W, y + 1, open - LABEL_W, ROW_H - 1);
                g2.fillRect(close, y + 1, getWidth() - close, ROW_H - 1);
                if (!f.active()) {
                    paintHatch(g2, new Rectangle(LABEL_W, y + 1, getWidth() - LABEL_W, ROW_H - 1), p);
                }
                // hover cell
                if (hover != null && hover.row() == r && hover.time() != null && hover.booking() == null && f.active()) {
                    double x = xOf(hover.time());
                    g2.setColor(p.accentSoft());
                    g2.fill(new RoundRectangle2D.Double(x + 2, y + 6, hw / 2 - 4, ROW_H - 12, 10, 10));
                    g2.setColor(p.accent());
                    Icons.of(Icons.PLUS, 16, p::accent).paintIcon(this, g2, (int) (x + hw / 4 - 8), y + ROW_H / 2 - 8);
                }
                // facility label
                g2.setColor(f.active() ? p.text() : p.muted());
                g2.setFont(Theme.font(Font.BOLD, 13));
                g2.drawString(f.name(), 16, y + 25);
                g2.setFont(Theme.font(Font.PLAIN, 11.5f));
                g2.setColor(p.muted());
                g2.drawString(f.type() + " · " + Money.format(f.hourlyRate()) + "/h" + (f.active() ? "" : " · inactive"),
                        16, y + 42);
            }
            g2.setColor(p.border());
            g2.drawLine(LABEL_W, HEADER_H - 6, LABEL_W, HEADER_H + facilities.size() * ROW_H);
            g2.drawLine(0, HEADER_H + facilities.size() * ROW_H, getWidth(), HEADER_H + facilities.size() * ROW_H);

            for (BookingView v : bookings) {
                int row = indexOf(v.facility());
                if (row < 0) {
                    continue;
                }
                paintBlock(g2, v, HEADER_H + row * ROW_H, p);
            }

            if (date.getDate().equals(shell.today())) {
                LocalTime now = LocalTime.now(shell.ctx().clock());
                if (now.getHour() >= FIRST_HOUR && now.getHour() < LAST_HOUR) {
                    int x = (int) xOf(now);
                    g2.setColor(p.danger());
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawLine(x, HEADER_H - 4, x, HEADER_H + facilities.size() * ROW_H);
                    g2.fillOval(x - 5, HEADER_H - 9, 10, 10);
                }
            }
            g2.dispose();
        }

        private int indexOf(Facility f) {
            for (int i = 0; i < facilities.size(); i++) {
                if (facilities.get(i).id() == f.id()) {
                    return i;
                }
            }
            return -1;
        }

        private void paintBlock(Graphics2D g2, BookingView v, int rowY, Palette p) {
            var b = v.booking();
            double x1 = xOf(b.start()) + 2;
            double x2 = xOf(b.end()) - 2;
            Shape s = new RoundRectangle2D.Double(x1, rowY + 6, x2 - x1, ROW_H - 12, 10, 10);
            blocks.add(new Block(s, v));
            Color tone = switch (b.status()) {
                case CHECKED_IN -> p.info();
                case COMPLETED -> p.success();
                default -> p.accent();
            };
            boolean hot = hover != null && hover.booking() == v;
            g2.setColor(Palette.alpha(tone, hot ? (p.dark() ? 110 : 70) : (p.dark() ? 70 : 38)));
            g2.fill(s);
            g2.setColor(tone);
            g2.fill(new RoundRectangle2D.Double(x1, rowY + 6, 4, ROW_H - 12, 4, 4));
            if (b.paymentStatus() == PaymentStatus.PENDING) {
                g2.setColor(p.warning());
                g2.fillOval((int) x2 - 12, rowY + 11, 7, 7);
            }
            Shape oldClip = g2.getClip();
            g2.clip(s);
            g2.setColor(p.text());
            g2.setFont(Theme.font(Font.BOLD, 12));
            g2.drawString(v.customer().fullName(), (int) x1 + 11, rowY + 26);
            g2.setFont(Theme.font(Font.PLAIN, 11));
            g2.setColor(p.muted());
            g2.drawString(b.start() + " – " + b.end(), (int) x1 + 11, rowY + 42);
            g2.setClip(oldClip);
        }

        private void paintHatch(Graphics2D g2, Rectangle r, Palette p) {
            Shape old = g2.getClip();
            g2.clip(r);
            g2.setColor(Palette.alpha(p.muted(), 40));
            for (int x = r.x - r.height; x < r.x + r.width; x += 10) {
                g2.drawLine(x, r.y + r.height, x + r.height, r.y);
            }
            g2.setClip(old);
        }
    }
}
