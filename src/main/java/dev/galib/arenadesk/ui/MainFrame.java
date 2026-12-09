package dev.galib.arenadesk.ui;

import dev.galib.arenadesk.AppContext;
import dev.galib.arenadesk.model.StaffUser;
import dev.galib.arenadesk.ui.components.Avatar;
import dev.galib.arenadesk.ui.components.Icons;
import dev.galib.arenadesk.ui.components.Toast;
import dev.galib.arenadesk.ui.components.Ui;
import dev.galib.arenadesk.ui.dialogs.BookingDialog;
import dev.galib.arenadesk.ui.theme.Palette;
import dev.galib.arenadesk.ui.theme.Theme;
import dev.galib.arenadesk.ui.views.BookingsView;
import dev.galib.arenadesk.ui.views.CustomersView;
import dev.galib.arenadesk.ui.views.DashboardView;
import dev.galib.arenadesk.ui.views.FacilitiesView;
import dev.galib.arenadesk.ui.views.ReportsView;
import dev.galib.arenadesk.ui.views.ScheduleView;
import dev.galib.arenadesk.ui.views.StaffView;
import dev.galib.arenadesk.ui.views.View;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** Main window: sidebar navigation on the left, the current page on the right. */
public class MainFrame extends JFrame implements Shell {
    private final AppContext ctx;
    private final StaffUser user;
    private final Runnable onLogout;
    private final Map<Page, View> views = new EnumMap<>(Page.class);
    private final Map<Page, NavItem> nav = new EnumMap<>(Page.class);
    private JPanel content;
    private Page current = Page.DASHBOARD;

    public MainFrame(AppContext ctx, StaffUser user, Runnable onLogout) {
        super("ArenaDesk · " + ctx.config().venueName());
        this.ctx = ctx;
        this.user = user;
        this.onLogout = onLogout;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImage(AppIcon.image());
        setMinimumSize(new Dimension(1180, 720));
        setSize(1360, 840);
        setLocationRelativeTo(null);
        build();
    }

    /** Builds (or rebuilds after a theme switch) the whole window content. */
    private void build() {
        views.clear();
        nav.clear();
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.palette().bg());
        root.add(sidebar(), BorderLayout.WEST);
        content = new JPanel(new CardLayout());
        content.setBackground(Theme.palette().bg());
        for (Page p : Page.values()) {
            if (p.adminOnly && !user.isAdmin()) {
                continue;
            }
            View v = create(p);
            views.put(p, v);
            content.add(v, p.name());
            Ui.shortcut(root, p.shortcut, () -> navigate(p));
        }
        root.add(content, BorderLayout.CENTER);
        Ui.shortcut(root, "ctrl N", () -> newBooking(null, null, null, null));
        Ui.shortcut(root, "ctrl T", this::toggleTheme);
        Ui.shortcut(root, "F5", this::dataChanged);
        setContentPane(root);
        navigate(current);
        revalidate();
    }

    private View create(Page p) {
        return switch (p) {
            case DASHBOARD -> new DashboardView(this);
            case SCHEDULE -> new ScheduleView(this);
            case BOOKINGS -> new BookingsView(this);
            case CUSTOMERS -> new CustomersView(this);
            case FACILITIES -> new FacilitiesView(this);
            case REPORTS -> new ReportsView(this);
            case STAFF -> new StaffView(this);
        };
    }

    private JComponent sidebar() {
        Palette p = Theme.palette();
        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(p.sidebar());
        side.setPreferredSize(new Dimension(236, 0));
        side.setBorder(BorderFactory.createEmptyBorder(22, 14, 18, 14));

        JPanel brand = Ui.transparent(new BorderLayout(10, 0));
        brand.add(new JLabel(Icons.of(Icons.LOGO, 34, p::accent)), BorderLayout.WEST);
        JPanel brandText = Ui.transparent(new GridLayout(2, 1));
        brandText.add(Ui.label("ArenaDesk", Font.BOLD, 17, Color.WHITE));
        brandText.add(Ui.label(ctx.config().venueName(), Font.PLAIN, 11.5f, p.sidebarMuted()));
        brand.add(brandText, BorderLayout.CENTER);
        brand.setBorder(BorderFactory.createEmptyBorder(0, 6, 26, 0));
        side.add(brand, BorderLayout.NORTH);

        JPanel items = Ui.transparent(null);
        items.setLayout(new BoxLayout(items, BoxLayout.Y_AXIS));
        items.add(section("MAIN"));
        for (Page page : Page.values()) {
            if (page.adminOnly && !user.isAdmin()) {
                continue;
            }
            if (page == Page.REPORTS) {
                items.add(Box.createVerticalStrut(14));
                items.add(section("ADMIN"));
            }
            NavItem item = new NavItem(page);
            nav.put(page, item);
            items.add(item);
            items.add(Box.createVerticalStrut(3));
        }
        side.add(items, BorderLayout.CENTER);

        JPanel bottom = Ui.transparent(null);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        NavItem theme = new NavItem(Theme.isDark() ? "Light mode" : "Dark mode",
                Theme.isDark() ? Icons.SUN : Icons.MOON, "Ctrl+T", this::toggleTheme);
        bottom.add(theme);
        bottom.add(Box.createVerticalStrut(10));
        JPanel userCard = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(p.sidebarActive());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }
        };
        userCard.setOpaque(false);
        userCard.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 6));
        userCard.add(new Avatar(user.fullName(), 34), BorderLayout.WEST);
        JPanel who = Ui.transparent(new GridLayout(2, 1));
        who.add(Ui.label(user.fullName(), Font.BOLD, 12.5f, Color.WHITE));
        who.add(Ui.label(user.role().label(), Font.PLAIN, 11.5f, p.sidebarMuted()));
        userCard.add(who, BorderLayout.CENTER);
        dev.galib.arenadesk.ui.components.Button logout =
                dev.galib.arenadesk.ui.components.Button.iconOnly(Icons.LOGOUT, "Sign out");
        logout.setIcon(Icons.of(Icons.LOGOUT, 16, p::sidebarMuted));
        logout.addActionListener(e -> {
            dispose();
            onLogout.run();
        });
        userCard.add(logout, BorderLayout.EAST);
        userCard.setMaximumSize(new Dimension(300, 60));
        userCard.setAlignmentX(LEFT_ALIGNMENT);
        bottom.add(userCard);
        side.add(bottom, BorderLayout.SOUTH);
        return side;
    }

    private static JComponent section(String text) {
        JLabel l = Ui.label(text, Font.BOLD, 10.5f, Theme.palette().sidebarMuted());
        l.setBorder(BorderFactory.createEmptyBorder(0, 12, 8, 0));
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    /** One clickable row in the sidebar. */
    private final class NavItem extends JPanel {
        private final Page page;
        private boolean hover;

        NavItem(Page page) {
            this(page.title, page.icon, page.shortcut.replace("ctrl ", "Ctrl+"), () -> navigate(page), page);
        }

        NavItem(String text, Icons.Painter icon, String hint, Runnable action) {
            this(text, icon, hint, action, null);
        }

        private NavItem(String text, Icons.Painter icon, String hint, Runnable action, Page page) {
            super(new BorderLayout(12, 0));
            this.page = page;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
            setMaximumSize(new Dimension(300, 40));
            setAlignmentX(LEFT_ALIGNMENT);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(text + " (" + hint + ")");
            Palette p = Theme.palette();
            JLabel l = new JLabel(text);
            l.setFont(Theme.font(Font.BOLD, 13));
            l.setIcon(Icons.of(icon, 18, () -> isActive() ? Color.WHITE : p.sidebarMuted()));
            l.setIconTextGap(12);
            l.setForeground(p.sidebarText());
            add(l, BorderLayout.CENTER);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    action.run();
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        boolean isActive() {
            return page != null && page == current;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Palette p = Theme.palette();
            if (isActive() || hover) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isActive() ? p.accent() : p.sidebarActive());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
            }
            ((JLabel) getComponent(0)).setForeground(isActive() ? Color.WHITE : p.sidebarText());
        }
    }

    // ---- Shell ----

    @Override
    public AppContext ctx() {
        return ctx;
    }

    @Override
    public StaffUser user() {
        return user;
    }

    @Override
    public LocalDate today() {
        return LocalDate.now(ctx.clock());
    }

    @Override
    public void navigate(Page page) {
        if (!views.containsKey(page)) {
            return;
        }
        current = page;
        views.get(page).refresh();
        ((CardLayout) content.getLayout()).show(content, page.name());
        nav.values().forEach(JComponent::repaint);
    }

    @Override
    public void newBooking(Long facilityId, LocalDate date, LocalTime start, Long customerId) {
        BookingDialog d = new BookingDialog(this, this, null, facilityId, date, start, customerId);
        d.setVisible(true);
        if (d.result() != null) {
            dataChanged();
            Toast.success(this, "Booking " + d.result().reference() + " confirmed");
        }
    }

    @Override
    public void dataChanged() {
        views.values().forEach(View::refresh);
    }

    private void toggleTheme() {
        Theme.setDark(!Theme.isDark());
        Theme.install();
        SwingUtilities.updateComponentTreeUI(this);
        build();
        Toast.info(this, Theme.isDark() ? "Dark mode on" : "Light mode on");
    }

    /** Shows a page without animation; used by the screenshot tool. */
    public void show(Page p) {
        navigate(p);
    }

    public View view(Page p) {
        return views.get(p);
    }
}
