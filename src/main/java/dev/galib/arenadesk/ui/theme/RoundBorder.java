package dev.galib.arenadesk.ui.theme;

import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.UIResource;

/** Rounded input border with an accent focus ring. */
public class RoundBorder extends AbstractBorder implements UIResource {
    private static final int ARC = 10;

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Palette p = Theme.palette();
        boolean focused = c.isFocusOwner() || (c instanceof javax.swing.JComboBox<?> cb && cb.isPopupVisible());
        if (focused && c.isEnabled()) {
            // border is painted after the content, so only stroke (never fill) here
            g2.setColor(Palette.alpha(p.accent(), 55));
            g2.setStroke(new java.awt.BasicStroke(3f));
            g2.drawRoundRect(x + 1, y + 1, w - 3, h - 3, ARC + 2, ARC + 2);
            g2.setStroke(new java.awt.BasicStroke(1f));
            g2.setColor(p.accent());
        } else {
            g2.setColor(p.border());
        }
        g2.drawRoundRect(x + 1, y + 1, w - 3, h - 3, ARC, ARC);
        g2.dispose();
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(7, 11, 7, 11);
    }

    @Override
    public Insets getBorderInsets(Component c, Insets insets) {
        insets.set(7, 11, 7, 11);
        return insets;
    }
}
