package dev.galib.arenadesk.ui.components;

import dev.galib.arenadesk.ui.theme.Palette;
import dev.galib.arenadesk.ui.theme.Theme;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;

/** Rounded flat button in four styles. */
public class Button extends JButton {

    public enum Kind { PRIMARY, SECONDARY, GHOST, DANGER }

    private final Kind kind;
    private boolean hover;

    public Button(String text, Kind kind) {
        this(text, kind, null);
    }

    public Button(String text, Kind kind, Icons.Painter icon) {
        super(text);
        this.kind = kind;
        setFont(Theme.font(Font.BOLD, 13));
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(8, text == null || text.isEmpty() ? 9 : 15, 8,
                text == null || text.isEmpty() ? 9 : 16));
        setIconTextGap(7);
        if (icon != null) {
            setIcon(Icons.of(icon, 16, this::textColor));
        }
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }
        });
    }

    public static Button iconOnly(Icons.Painter icon, String tooltip) {
        Button b = new Button("", Kind.GHOST, icon);
        b.setToolTipText(tooltip);
        b.getAccessibleContext().setAccessibleName(tooltip);
        return b;
    }

    private Color textColor() {
        Palette p = Theme.palette();
        if (!isEnabled()) {
            return p.muted();
        }
        return switch (kind) {
            case PRIMARY -> Color.WHITE;
            case DANGER -> p.danger();
            default -> p.text();
        };
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        d.height = Math.max(d.height, 36);
        return d;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Palette p = Theme.palette();
        boolean pressed = getModel().isPressed();
        int w = getWidth();
        int h = getHeight();
        switch (kind) {
            case PRIMARY -> {
                g2.setColor(!isEnabled() ? p.border() : (hover || pressed) ? p.accentHover() : p.accent());
                g2.fillRoundRect(0, 0, w, h, 12, 12);
            }
            case SECONDARY -> {
                g2.setColor(hover ? p.surfaceAlt() : p.surface());
                g2.fillRoundRect(0, 0, w - 1, h - 1, 12, 12);
                g2.setColor(p.border());
                g2.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);
            }
            case DANGER -> {
                g2.setColor(hover && isEnabled() ? p.dangerSoft() : p.surface());
                g2.fillRoundRect(0, 0, w - 1, h - 1, 12, 12);
                g2.setColor(isEnabled() ? Palette.alpha(p.danger(), 120) : p.border());
                g2.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);
            }
            case GHOST -> {
                if (hover && isEnabled()) {
                    g2.setColor(p.dark() ? p.surfaceAlt() : p.border());
                    g2.fillRoundRect(0, 0, w, h, 12, 12);
                }
            }
        }
        if (isFocusOwner()) {
            g2.setColor(Palette.alpha(p.accent(), 140));
            g2.drawRoundRect(1, 1, w - 3, h - 3, 11, 11);
        }
        g2.dispose();
        setForeground(textColor());
        super.paintComponent(g);
    }
}
