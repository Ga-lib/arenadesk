package dev.galib.arenadesk.ui.components;

import dev.galib.arenadesk.ui.theme.Palette;
import dev.galib.arenadesk.ui.theme.Theme;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.util.List;
import javax.swing.JComponent;

/** Donut chart with a total in the middle and a legend underneath. */
public class DonutChart extends JComponent {
    public record Slice(String label, double value, Color color) {
    }

    private final List<Slice> slices;
    private final String centerLabel;

    public DonutChart(List<Slice> slices, String centerLabel) {
        this.slices = slices;
        this.centerLabel = centerLabel;
        setPreferredSize(new Dimension(260, 250));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        Palette p = Theme.palette();
        double total = slices.stream().mapToDouble(Slice::value).sum();
        int legendH = ((slices.size() + 1) / 2) * 22 + 8;
        int size = Math.min(getWidth() - 20, getHeight() - legendH - 6);
        int x = (getWidth() - size) / 2;
        int y = 4;
        float thick = Math.max(14, size * 0.16f);
        g2.setStroke(new BasicStroke(thick, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
        double inset = thick / 2.0;
        Arc2D.Double arc = new Arc2D.Double();
        g2.setColor(p.dark() ? p.surfaceAlt() : p.bg());
        arc.setArc(x + inset, y + inset, size - thick, size - thick, 0, 360, Arc2D.OPEN);
        g2.draw(arc);
        double angle = 90;
        for (Slice s : slices) {
            if (total == 0 || s.value() == 0) {
                continue;
            }
            double extent = -360 * s.value() / total;
            g2.setColor(s.color());
            arc.setArc(x + inset, y + inset, size - thick, size - thick, angle, extent + 1.5, Arc2D.OPEN);
            g2.draw(arc);
            angle += extent;
        }
        g2.setColor(p.text());
        g2.setFont(Theme.font(Font.BOLD, 26));
        FontMetrics fm = g2.getFontMetrics();
        String t = String.format("%.0f", total);
        g2.drawString(t, getWidth() / 2 - fm.stringWidth(t) / 2, y + size / 2 + 6);
        g2.setColor(p.muted());
        g2.setFont(Theme.font(Font.PLAIN, 12));
        fm = g2.getFontMetrics();
        g2.drawString(centerLabel, getWidth() / 2 - fm.stringWidth(centerLabel) / 2, y + size / 2 + 26);

        int ly = y + size + 18;
        int colW = getWidth() / 2;
        for (int i = 0; i < slices.size(); i++) {
            Slice s = slices.get(i);
            int lx = 14 + (i % 2) * colW;
            int yy = ly + (i / 2) * 22;
            g2.setColor(s.color());
            g2.fillRoundRect(lx, yy - 9, 10, 10, 4, 4);
            g2.setColor(p.text());
            g2.drawString(s.label() + "  ", lx + 16, yy);
            g2.setColor(p.muted());
            String pct = total == 0 ? "0%" : String.format("%.0f%%", 100 * s.value() / total);
            g2.drawString(pct, lx + 16 + fm.stringWidth(s.label() + "  "), yy);
        }
        g2.dispose();
    }
}
