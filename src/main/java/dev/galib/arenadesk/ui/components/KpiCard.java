package dev.galib.arenadesk.ui.components;

import dev.galib.arenadesk.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Dashboard number tile: icon, label, big value and a short note. */
public class KpiCard extends Card {

    public KpiCard(String label, String value, String note, Icons.Painter icon, Color tone, Color toneSoft) {
        super(new BorderLayout(14, 0), 16);
        JComponent badge = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(toneSoft);
                g2.fillRoundRect(0, 0, 44, 44, 14, 14);
                Icons.of(icon, 22, () -> tone).paintIcon(this, g2, 11, 11);
                g2.dispose();
            }
        };
        badge.setPreferredSize(new java.awt.Dimension(44, 44));
        JPanel iconWrap = Ui.transparent(new BorderLayout());
        iconWrap.add(badge, BorderLayout.NORTH);
        add(iconWrap, BorderLayout.WEST);

        JPanel texts = Ui.transparent(new GridLayout(3, 1, 0, 1));
        texts.add(Ui.label(label, Font.PLAIN, 12.5f, Theme.palette().muted()));
        JLabel v = Ui.label(value, Font.BOLD, 24, null);
        texts.add(v);
        texts.add(Ui.label(note, Font.PLAIN, 12, Theme.palette().muted()));
        texts.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        add(texts, BorderLayout.CENTER);
    }
}
