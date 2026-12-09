package dev.galib.arenadesk;

import dev.galib.arenadesk.config.AppConfig;
import dev.galib.arenadesk.repository.DataAccessException;
import dev.galib.arenadesk.ui.LoginFrame;
import dev.galib.arenadesk.ui.MainFrame;
import dev.galib.arenadesk.ui.components.Money;
import dev.galib.arenadesk.ui.theme.Theme;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/** Application entry point. */
public final class App {

    private App() {
    }

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "lcd");
        System.setProperty("swing.aatext", "true");
        AppConfig config = AppConfig.load();
        Money.setCurrency(config.currency());
        Theme.setDark(config.darkTheme());
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            AppContext ctx;
            try {
                ctx = AppContext.create(config);
            } catch (DataAccessException ex) {
                JOptionPane.showMessageDialog(null, ex.getMessage() + "\n\n" + rootCause(ex)
                        + "\n\nCheck arenadesk.properties, or remove it to start in demo mode.",
                        "Database not reachable", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
                return;
            }
            showLogin(ctx);
        });
    }

    static void showLogin(AppContext ctx) {
        new LoginFrame(ctx, user -> new MainFrame(ctx, user, () -> showLogin(ctx)).setVisible(true)).setVisible(true);
    }

    private static String rootCause(Throwable t) {
        while (t.getCause() != null) {
            t = t.getCause();
        }
        return t.getMessage();
    }
}
