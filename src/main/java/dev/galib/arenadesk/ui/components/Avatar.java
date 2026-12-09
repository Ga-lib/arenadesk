package dev.galib.arenadesk.ui.components;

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

/** Round avatar with initials; the colour is derived from the name so it stays stable. */
public class Avatar extends JComponent {
    private final String initials;
    private final Color color;
    private final int size;

    public Avatar(String name, int size) {
        this.size = size;
        String[] parts = name == null ? new String[] {"?"} : name.trim().split("\\s+");
        String i = parts[0].substring(0, 1) + (parts.length > 1 ? parts[parts.length - 1].substring(0, 1) : "");
        this.initials = i.toUpperCase();
        Color[] series = Theme.palette().series();
        this.color = series[Math.floorMod(name == null ? 0 : name.hashCode(), series.length)];
        setPreferredSize(new Dimension(size, size));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(Palette.alpha(color, 45));
        g2.fillOval(0, 0, size, size);
        g2.setColor(color);
        g2.setFont(Theme.font(Font.BOLD, size * 0.38f));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(initials, (size - fm.stringWidth(initials)) / 2, (size + fm.getAscent() - fm.getDescent()) / 2);
        g2.dispose();
    }
}
