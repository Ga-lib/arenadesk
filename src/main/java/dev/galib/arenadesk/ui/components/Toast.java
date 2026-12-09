package dev.galib.arenadesk.ui.components;

import dev.galib.arenadesk.ui.theme.Palette;
import dev.galib.arenadesk.ui.theme.Theme;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.JRootPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/** Non-blocking notification that slides in at the bottom right and fades out. */
public final class Toast extends JComponent {
    private final String message;
    private final boolean success;
    private float alpha = 0f;

    private Toast(String message, boolean success) {
        this.message = message;
        this.success = success;
        setFont(Theme.font(Font.BOLD, 13));
    }

    public static void success(java.awt.Component anyChild, String message) {
        show(anyChild, message, true);
    }

    public static void info(java.awt.Component anyChild, String message) {
        show(anyChild, message, false);
    }

    private static void show(java.awt.Component anyChild, String message, boolean success) {
        JRootPane root = SwingUtilities.getRootPane(anyChild);
        if (root == null) {
            return;
        }
        JLayeredPane layer = root.getLayeredPane();
        Toast t = new Toast(message, success);
        FontMetrics fm = t.getFontMetrics(t.getFont());
        int w = fm.stringWidth(message) + 62;
        int h = 46;
        t.setBounds(layer.getWidth() - w - 24, layer.getHeight() - h - 24, w, h);
        layer.add(t, JLayeredPane.POPUP_LAYER);
        long started = System.currentTimeMillis();
        Timer timer = new Timer(16, null);
        timer.addActionListener(e -> {
            long ms = System.currentTimeMillis() - started;
            t.alpha = ms < 200 ? ms / 200f : ms > 2800 ? Math.max(0, 1 - (ms - 2800) / 300f) : 1f;
            t.repaint();
            if (ms > 3100) {
                timer.stop();
                layer.remove(t);
                layer.repaint(t.getBounds());
            }
        });
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setComposite(AlphaComposite.SrcOver.derive(alpha));
        Palette p = Theme.palette();
        g2.setColor(p.dark() ? p.surfaceAlt() : p.text());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
        Color tone = success ? p.success() : p.info();
        g2.setColor(tone);
        g2.fillOval(16, getHeight() / 2 - 10, 20, 20);
        Icons.of(success ? Icons.CHECK : Icons.CLOCK, 14, () -> Color.WHITE).paintIcon(this, g2, 19, getHeight() / 2 - 7);
        g2.setColor(p.dark() ? p.text() : p.surface());
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(message, 46, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
        g2.dispose();
    }
}
