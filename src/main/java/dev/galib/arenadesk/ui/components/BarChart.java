package dev.galib.arenadesk.ui.components;

import dev.galib.arenadesk.ui.theme.Palette;
import dev.galib.arenadesk.ui.theme.Theme;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.JComponent;

/** Vertical bar chart. The tallest bar is highlighted; hovering shows the exact value. */
public class BarChart extends JComponent {
    private final List<String> labels;
    private final double[] values;
    private final String unit;
    private int hover = -1;

    public BarChart(List<String> labels, double[] values, String unit) {
        this.labels = labels;
        this.values = values;
        this.unit = unit;
        setPreferredSize(new Dimension(400, 220));
        MouseAdapter m = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int slot = (getWidth() - 8) / Math.max(1, values.length);
                int i = slot == 0 ? -1 : (e.getX() - 4) / slot;
                i = i < 0 || i >= values.length ? -1 : i;
                if (i != hover) {
                    hover = i;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = -1;
                repaint();
            }
        };
        addMouseMotionListener(m);
        addMouseListener(m);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        Palette p = Theme.palette();
        double max = 0;
        int top = 0;
        for (int i = 0; i < values.length; i++) {
            if (values[i] > max) {
                max = values[i];
                top = i;
            }
        }
        int bottom = 24;
        int h = getHeight() - bottom - 22;
        int slot = (getWidth() - 8) / Math.max(1, values.length);
        int barW = Math.max(4, (int) (slot * 0.62));
        g2.setFont(Theme.font(Font.PLAIN, 10.5f));
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i < values.length; i++) {
            int x = 4 + i * slot + (slot - barW) / 2;
            int bh = max == 0 ? 0 : (int) Math.round(values[i] / max * h);
            g2.setColor(p.dark() ? p.surfaceAlt() : p.bg());
            g2.fillRoundRect(x, 22, barW, h, 6, 6);
            g2.setColor(i == top || i == hover ? p.accent() : Palette.alpha(p.accent(), p.dark() ? 120 : 95));
            if (bh > 0) {
                g2.fillRoundRect(x, 22 + h - bh, barW, bh, 6, 6);
            }
            if (i % 2 == 0 || values.length <= 12) {
                g2.setColor(p.muted());
                String t = labels.get(i);
                g2.drawString(t, x + barW / 2 - fm.stringWidth(t) / 2, getHeight() - 6);
            }
            if (i == hover) {
                String t = String.format("%.0f %s", values[i], unit);
                g2.setFont(Theme.font(Font.BOLD, 11.5f));
                FontMetrics bf = g2.getFontMetrics();
                int tw = bf.stringWidth(t) + 14;
                int tx = Math.min(Math.max(0, x + barW / 2 - tw / 2), getWidth() - tw);
                g2.setColor(p.dark() ? p.surfaceAlt() : p.text());
                g2.fillRoundRect(tx, 0, tw, 20, 8, 8);
                g2.setColor(p.dark() ? p.text() : p.surface());
                g2.drawString(t, tx + 7, 14);
                g2.setFont(Theme.font(Font.PLAIN, 10.5f));
            }
        }
        g2.dispose();
    }
}
