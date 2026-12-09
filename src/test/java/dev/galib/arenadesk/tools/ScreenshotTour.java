package dev.galib.arenadesk.tools;

import dev.galib.arenadesk.AppContext;
import dev.galib.arenadesk.config.AppConfig;
import dev.galib.arenadesk.model.BookingStatus;
import dev.galib.arenadesk.model.BookingView;
import dev.galib.arenadesk.model.StaffUser;
import dev.galib.arenadesk.service.DemoData;
import dev.galib.arenadesk.ui.LoginFrame;
import dev.galib.arenadesk.ui.MainFrame;
import dev.galib.arenadesk.ui.Page;
import dev.galib.arenadesk.ui.dialogs.BookingDetailsDialog;
import dev.galib.arenadesk.ui.dialogs.BookingDialog;
import dev.galib.arenadesk.ui.theme.Theme;
import java.awt.Dialog;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicReference;
import javax.imageio.ImageIO;
import javax.swing.JDialog;
import javax.swing.RootPaneContainer;
import javax.swing.SwingUtilities;

/**
 * Developer tool that renders every screen to PNG for the README.
 * Run with a display (or under xvfb-run):
 * {@code mvn test-compile exec:java -Dexec.mainClass=dev.galib.arenadesk.tools.ScreenshotTour -Dexec.classpathScope=test}
 */
public final class ScreenshotTour {
    private static File out;

    public static void main(String[] args) throws Exception {
        out = new File(args.length > 0 ? args[0] : "docs/screenshots");
        out.mkdirs();
        AppConfig config = AppConfig.load();
        AppContext ctx = AppContext.create(config);
        StaffUser admin = ctx.auth().login(DemoData.ADMIN_USER, DemoData.ADMIN_PASSWORD.toCharArray());
        for (boolean dark : new boolean[] {false, true}) {
            String suffix = dark ? "-dark" : "";
            on(() -> {
                Theme.setDark(dark);
                Theme.install();
            });
            LoginFrame login = call(() -> {
                LoginFrame f = new LoginFrame(ctx, u -> { });
                f.prefill(DemoData.ADMIN_USER, DemoData.ADMIN_PASSWORD);
                f.setVisible(true);
                return f;
            });
            shoot(login, "login" + suffix);
            on(login::dispose);

            MainFrame main = call(() -> {
                MainFrame f = new MainFrame(ctx, admin, () -> { });
                f.setSize(1440, 900);
                f.setVisible(true);
                return f;
            });
            Page[] pages = dark ? new Page[] {Page.DASHBOARD, Page.SCHEDULE}
                    : new Page[] {Page.DASHBOARD, Page.SCHEDULE, Page.BOOKINGS, Page.CUSTOMERS, Page.FACILITIES,
                        Page.REPORTS, Page.STAFF};
            for (Page p : pages) {
                on(() -> main.show(p));
                if (p == Page.SCHEDULE) {
                    on(() -> ((dev.galib.arenadesk.ui.views.ScheduleView) main.view(p)).showDate(main.today().plusDays(1)));
                }
                shoot(main, p.name().toLowerCase() + suffix);
            }
            if (!dark) {
                on(() -> main.show(Page.SCHEDULE));
                JDialog nb = call(() -> {
                    BookingDialog d = new BookingDialog(main, main, null,
                            ctx.facilities().bookable().get(2).id(), main.today().plusDays(2), LocalTime.of(18, 0), ctx.customers().all().get(3).id());
                    return show(d);
                });
                shoot(nb, "new-booking");
                on(nb::dispose);
                BookingView sample = ctx.bookings().list(main.today(), main.today().plusDays(3)).stream()
                        .filter(v -> v.booking().status() == BookingStatus.CONFIRMED).findFirst().orElseThrow();
                JDialog det = call(() -> show(new BookingDetailsDialog(main.getContentPane(), main, sample)));
                shoot(det, "booking-details");
                on(det::dispose);
            }
            on(main::dispose);
        }
        System.out.println("Screenshots written to " + out.getAbsolutePath());
        System.exit(0);
    }

    private static JDialog show(JDialog d) {
        d.setModalityType(Dialog.ModalityType.MODELESS);
        d.setVisible(true);
        return d;
    }

    private static void shoot(Window w, String name) throws Exception {
        Thread.sleep(700);
        AtomicReference<BufferedImage> img = new AtomicReference<>();
        on(() -> {
            java.awt.Container c = ((RootPaneContainer) w).getRootPane();
            int scale = 2;
            BufferedImage bi = new BufferedImage(c.getWidth() * scale, c.getHeight() * scale, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = bi.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.scale(scale, scale);
            c.paint(g);
            g.dispose();
            img.set(bi);
        });
        ImageIO.write(img.get(), "png", new File(out, name + ".png"));
        System.out.println("  " + name + ".png");
    }

    private static void on(Runnable r) throws Exception {
        SwingUtilities.invokeAndWait(r);
    }

    private static <T> T call(java.util.concurrent.Callable<T> c) throws Exception {
        AtomicReference<T> ref = new AtomicReference<>();
        AtomicReference<Exception> err = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> {
            try {
                ref.set(c.call());
            } catch (Exception e) {
                err.set(e);
            }
        });
        if (err.get() != null) {
            throw err.get();
        }
        return ref.get();
    }
}
