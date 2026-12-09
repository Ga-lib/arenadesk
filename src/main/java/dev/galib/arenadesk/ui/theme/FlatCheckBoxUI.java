package dev.galib.arenadesk.ui.theme;

import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import javax.swing.AbstractButton;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.metal.MetalCheckBoxUI;

/** Rounded check box with an accent fill when selected. */
public class FlatCheckBoxUI extends MetalCheckBoxUI {

    public static ComponentUI createUI(JComponent c) {
        return new FlatCheckBoxUI();
    }

    @Override
    public Icon getDefaultIcon() {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Palette p = Theme.palette();
                boolean on = ((AbstractButton) c).isSelected();
                g2.setColor(on ? p.accent() : p.surface());
                g2.fillRoundRect(x, y, 16, 16, 6, 6);
                if (!on) {
                    g2.setColor(p.muted());
                    g2.drawRoundRect(x, y, 15, 15, 6, 6);
                } else {
                    g2.setColor(java.awt.Color.WHITE);
                    g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    Path2D tick = new Path2D.Double();
                    tick.moveTo(x + 4, y + 8.5);
                    tick.lineTo(x + 7, y + 11.5);
                    tick.lineTo(x + 12, y + 5);
                    g2.draw(tick);
                }
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 16;
            }

            @Override
            public int getIconHeight() {
                return 16;
            }
        };
    }
}
