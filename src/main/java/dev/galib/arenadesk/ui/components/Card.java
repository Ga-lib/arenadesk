package dev.galib.arenadesk.ui.components;

import dev.galib.arenadesk.ui.theme.Palette;
import dev.galib.arenadesk.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/** Rounded surface with a soft shadow, the base container of every screen section. */
public class Card extends JPanel {

    public Card() {
        this(new BorderLayout(), 18);
    }

    public Card(LayoutManager layout, int padding) {
        super(layout);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(padding, padding + 2, padding, padding + 2));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Palette p = Theme.palette();
        int w = getWidth();
        int h = getHeight();
        if (!p.dark()) {
            g2.setColor(new java.awt.Color(15, 23, 42, 10));
            g2.fillRoundRect(0, 2, w, h - 1, 18, 18);
        }
        g2.setColor(p.surface());
        g2.fillRoundRect(0, 0, w - 1, h - 3, 16, 16);
        g2.setColor(p.border());
        g2.drawRoundRect(0, 0, w - 1, h - 3, 16, 16);
        g2.dispose();
    }

    @Override
    public java.awt.Insets getInsets() {
        java.awt.Insets i = super.getInsets();
        return new java.awt.Insets(i.top, i.left, i.bottom + 3, i.right);
    }
}
