package dev.galib.arenadesk.ui;

import dev.galib.arenadesk.AppContext;
import dev.galib.arenadesk.model.StaffUser;
import dev.galib.arenadesk.service.DemoData;
import dev.galib.arenadesk.service.ServiceException;
import dev.galib.arenadesk.ui.components.Button;
import dev.galib.arenadesk.ui.components.Icons;
import dev.galib.arenadesk.ui.components.TextInput;
import dev.galib.arenadesk.ui.components.Ui;
import dev.galib.arenadesk.ui.theme.Palette;
import dev.galib.arenadesk.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.SwingWorker;

/** Sign-in window with a branded side panel. */
public class LoginFrame extends JFrame {
    private final AppContext ctx;
    private final Consumer<StaffUser> onLogin;
    private final TextInput username = new TextInput("Username");
    private final JPasswordField password = new JPasswordField();
    private final JLabel error = new JLabel(" ");
    private final Button signIn = new Button("Sign in", Button.Kind.PRIMARY);

    public LoginFrame(AppContext ctx, Consumer<StaffUser> onLogin) {
        super("ArenaDesk · Sign in");
        this.ctx = ctx;
        this.onLogin = onLogin;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImage(AppIcon.image());
        build();
        setSize(980, 620);
        setMinimumSize(new Dimension(860, 560));
        setLocationRelativeTo(null);
    }

    private void build() {
        JPanel root = new JPanel(new GridLayout(1, 2));
        root.add(brandPanel());
        root.add(formPanel());
        setContentPane(root);
    }

    private JComponent brandPanel() {
        JPanel brand = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Palette p = Theme.palette();
                g2.setPaint(new GradientPaint(0, 0, p.accent(), getWidth(), getHeight(), Palette.hex("#0EA5E9")));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 22));
                g2.fill(new Ellipse2D.Double(getWidth() - 260, -120, 420, 420));
                g2.fill(new Ellipse2D.Double(-140, getHeight() - 220, 360, 360));
                g2.setColor(new Color(255, 255, 255, 30));
                g2.setStroke(new java.awt.BasicStroke(2f));
                g2.drawRoundRect(60, getHeight() / 2 + 40, getWidth() - 120, 120, 60, 60);
                g2.drawLine(getWidth() / 2, getHeight() / 2 + 40, getWidth() / 2, getHeight() / 2 + 160);
                g2.drawOval(getWidth() / 2 - 22, getHeight() / 2 + 78, 44, 44);
                g2.dispose();
            }
        };
        brand.setBorder(BorderFactory.createEmptyBorder(44, 48, 44, 48));
        JPanel top = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 10, 0));
        JLabel logo = new JLabel(Icons.of(g -> {
            g.setColor(new Color(255, 255, 255, 50));
            Icons.LOGO.paint(g);
        }, 36, () -> new Color(255, 255, 255, 50)));
        top.add(logo);
        top.add(Ui.label("ArenaDesk", Font.BOLD, 22, Color.WHITE));
        brand.add(top, BorderLayout.NORTH);

        JPanel copy = Ui.transparent(null);
        copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));
        copy.setBorder(BorderFactory.createEmptyBorder(48, 0, 0, 0));
        copy.add(Ui.label("Run your sports venue", Font.BOLD, 30, Color.WHITE));
        copy.add(Ui.label("from one desk.", Font.BOLD, 30, Color.WHITE));
        copy.add(Box.createVerticalStrut(14));
        for (String line : new String[] {"Conflict-free bookings with live pricing",
            "Visual day schedule for every court and pool", "Revenue, utilisation and customer insights"}) {
            JLabel l = Ui.label("  " + line, Font.PLAIN, 14, new Color(255, 255, 255, 225));
            l.setIcon(Icons.of(Icons.CHECK, 16, () -> Color.WHITE));
            l.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 24));
            copy.add(l);
        }
        brand.add(copy, BorderLayout.CENTER);
        brand.add(Ui.label("Desktop edition · Java 17 · Swing", Font.PLAIN, 12, new Color(255, 255, 255, 170)),
                BorderLayout.SOUTH);
        return brand;
    }

    private JComponent formPanel() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(Theme.palette().surface());
        JPanel form = Ui.transparent(null);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(340, 430));

        JLabel h = Ui.label("Welcome back", Font.BOLD, 26, null);
        JLabel sub = Ui.muted("Sign in to manage bookings and facilities.");
        password.setFont(Theme.font(Font.PLAIN, 13));
        password.setPreferredSize(new Dimension(340, 40));
        password.getAccessibleContext().setAccessibleName("Password");
        username.setPreferredSize(new Dimension(340, 40));
        error.setForeground(Theme.palette().danger());
        error.setFont(Theme.font(Font.BOLD, 12.5f));
        signIn.setPreferredSize(new Dimension(340, 42));
        signIn.addActionListener(e -> attempt());
        password.addActionListener(e -> attempt());
        username.addActionListener(e -> password.requestFocusInWindow());

        for (JComponent c : new JComponent[] {h, sub}) {
            c.setAlignmentX(LEFT_ALIGNMENT);
            form.add(c);
        }
        form.add(Box.createVerticalStrut(26));
        addField(form, "Username", username);
        addField(form, "Password", password);
        error.setAlignmentX(LEFT_ALIGNMENT);
        form.add(error);
        form.add(Box.createVerticalStrut(10));
        JPanel btnWrap = Ui.transparent(new BorderLayout());
        btnWrap.add(signIn);
        btnWrap.setAlignmentX(LEFT_ALIGNMENT);
        btnWrap.setMaximumSize(new Dimension(340, 42));
        form.add(btnWrap);
        form.add(Box.createVerticalStrut(22));

        JPanel hint = new JPanel(new GridLayout(3, 1, 0, 2)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.palette().accentSoft());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
            }
        };
        hint.setOpaque(false);
        hint.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        hint.add(Ui.label("Demo accounts", Font.BOLD, 12, Theme.palette().accent()));
        hint.add(Ui.label("Admin  ·  " + DemoData.ADMIN_USER + " / " + DemoData.ADMIN_PASSWORD, Font.PLAIN, 12, null));
        hint.add(Ui.label("Front desk  ·  " + DemoData.STAFF_USER + " / " + DemoData.STAFF_PASSWORD, Font.PLAIN, 12, null));
        hint.setAlignmentX(LEFT_ALIGNMENT);
        hint.setMaximumSize(new Dimension(340, 80));
        form.add(hint);
        outer.add(form);
        return outer;
    }

    private static void addField(JPanel form, String label, JComponent field) {
        JLabel l = Ui.label(label, Font.BOLD, 12, Theme.palette().muted());
        l.setAlignmentX(LEFT_ALIGNMENT);
        l.setLabelFor(field);
        form.add(l);
        form.add(Box.createVerticalStrut(5));
        field.setAlignmentX(LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(340, 40));
        form.add(field);
        form.add(Box.createVerticalStrut(14));
    }

    /** Fills the fields (used by the screenshot tool and the demo). */
    public void prefill(String user, String pass) {
        username.setText(user);
        password.setText(pass);
    }

    private void attempt() {
        String user = username.getText();
        char[] pass = password.getPassword();
        signIn.setEnabled(false);
        signIn.setText("Signing in…");
        error.setText(" ");
        // hashing is deliberately slow, so do it off the event thread
        new SwingWorker<StaffUser, Void>() {
            @Override
            protected StaffUser doInBackground() {
                return ctx.auth().login(user, pass);
            }

            @Override
            protected void done() {
                signIn.setEnabled(true);
                signIn.setText("Sign in");
                try {
                    StaffUser u = get();
                    dispose();
                    onLogin.accept(u);
                } catch (java.util.concurrent.ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    error.setText(cause instanceof ServiceException ? cause.getMessage() : "Sign-in failed: " + cause);
                    password.setText("");
                    password.requestFocusInWindow();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }
}
