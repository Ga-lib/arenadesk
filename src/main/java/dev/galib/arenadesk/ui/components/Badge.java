package dev.galib.arenadesk.ui.components;

import dev.galib.arenadesk.model.BookingStatus;
import dev.galib.arenadesk.model.PaymentStatus;
import dev.galib.arenadesk.ui.theme.Palette;
import dev.galib.arenadesk.ui.theme.Theme;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;

/** Small coloured pill label, e.g. "Paid" or "Cancelled". */
public class Badge extends JComponent {
    public enum Tone { ACCENT, SUCCESS, WARNING, DANGER, INFO, NEUTRAL }

    private String text = "";
    private Tone tone = Tone.NEUTRAL;

    public Badge() {
        setFont(Theme.font(Font.BOLD, 11.5f));
    }

    public Badge(String text, Tone tone) {
        this();
        set(text, tone);
    }

    public final void set(String text, Tone tone) {
        this.text = text == null ? "" : text;
        this.tone = tone;
        revalidate();
        repaint();
    }

    public static Tone toneOf(Object value) {
        if (value instanceof BookingStatus s) {
            return switch (s) {
                case CONFIRMED -> Tone.ACCENT;
                case CHECKED_IN -> Tone.INFO;
                case COMPLETED -> Tone.SUCCESS;
                case CANCELLED -> Tone.DANGER;
            };
        }
        if (value instanceof PaymentStatus s) {
            return switch (s) {
                case PAID -> Tone.SUCCESS;
                case PENDING -> Tone.WARNING;
                case REFUNDED -> Tone.NEUTRAL;
            };
        }
        if (value instanceof Boolean b) {
            return b ? Tone.SUCCESS : Tone.NEUTRAL;
        }
        return Tone.NEUTRAL;
    }

    static Color[] colors(Tone tone) {
        Palette p = Theme.palette();
        return switch (tone) {
            case ACCENT -> new Color[] {p.accent(), p.accentSoft()};
            case SUCCESS -> new Color[] {p.success(), p.successSoft()};
            case WARNING -> new Color[] {p.warning(), p.warningSoft()};
            case DANGER -> new Color[] {p.danger(), p.dangerSoft()};
            case INFO -> new Color[] {p.info(), p.infoSoft()};
            case NEUTRAL -> new Color[] {p.muted(), p.dark() ? p.surfaceAlt() : p.bg()};
        };
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(fm.stringWidth(text) + 30, 24);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        Color[] c = colors(tone);
        FontMetrics fm = g2.getFontMetrics(getFont());
        int w = fm.stringWidth(text) + 29;
        int h = 22;
        int y = (getHeight() - h) / 2;
        g2.setColor(c[1]);
        g2.fillRoundRect(0, y, w, h, h, h);
        g2.setColor(c[0]);
        g2.fillOval(9, y + h / 2 - 3, 6, 6);
        g2.setFont(getFont());
        g2.drawString(text, 19, y + (h + fm.getAscent() - fm.getDescent()) / 2);
        g2.dispose();
    }
}
