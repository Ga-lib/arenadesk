package dev.galib.arenadesk.ui.components;

import dev.galib.arenadesk.ui.theme.Theme;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

/** Small factory helpers that keep spacing and typography consistent. */
public final class Ui {

    private Ui() {
    }

    public static JLabel title(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(Font.BOLD, 22));
        return l;
    }

    public static JLabel heading(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(Font.BOLD, 15));
        return l;
    }

    public static JLabel muted(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(Theme.palette().muted());
        l.setFont(Theme.font(Font.PLAIN, 12.5f));
        return l;
    }

    public static JLabel label(String text, int style, float size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(style, size));
        if (color != null) {
            l.setForeground(color);
        }
        return l;
    }

    /** Transparent row of components, aligned left or right. */
    public static JPanel row(int align, int gap, Component... items) {
        JPanel p = new JPanel(new FlowLayout(align, gap, 0));
        p.setOpaque(false);
        for (Component c : items) {
            p.add(c);
        }
        return p;
    }

    public static JPanel transparent(java.awt.LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }

    public static JScrollPane scroll(JComponent c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Theme.palette().surface());
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    /** Page header: big title, subtitle and actions on the right. */
    public static JPanel pageHeader(String title, String subtitle, Component... actions) {
        JPanel header = transparent(new java.awt.BorderLayout());
        JPanel texts = transparent(new java.awt.GridLayout(2, 1, 0, 2));
        texts.add(title(title));
        texts.add(muted(subtitle));
        header.add(texts, java.awt.BorderLayout.WEST);
        header.add(row(FlowLayout.RIGHT, 8, actions), java.awt.BorderLayout.EAST);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        return header;
    }

    /** Two-column form builder (label above field). */
    public static final class Form {
        private final JPanel panel = transparent(new GridBagLayout());
        private int row;

        public Form add(String label, JComponent field) {
            return add(label, field, 2);
        }

        /** span 1 = half width (two fields per row), 2 = full width. */
        public Form add(String label, JComponent field, int span) {
            int col = span == 2 ? 0 : (row % 2);
            if (span == 2 && row % 2 == 1) {
                row++;
                col = 0;
            }
            int gridy = (row / 2) * 2;
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = col;
            c.gridy = gridy;
            c.gridwidth = span;
            c.anchor = GridBagConstraints.WEST;
            c.fill = GridBagConstraints.HORIZONTAL;
            c.weightx = 1;
            c.insets = new Insets(0, col == 1 ? 12 : 0, 4, 0);
            JLabel l = new JLabel(label);
            l.setFont(Theme.font(Font.BOLD, 12));
            l.setForeground(Theme.palette().muted());
            l.setLabelFor(field);
            panel.add(l, c);
            c.gridy = gridy + 1;
            c.insets = new Insets(0, col == 1 ? 12 : 0, 14, 0);
            panel.add(field, c);
            row += span;
            return this;
        }

        public JPanel build() {
            GridBagConstraints c = new GridBagConstraints();
            c.gridy = 999;
            c.weighty = 1;
            panel.add(Box.createGlue(), c);
            return panel;
        }
    }

    /** Card header: bold title with a muted line below, optional actions on the right. */
    public static JPanel pageHeaderSmall(String title, String subtitle, Component... actions) {
        JPanel header = transparent(new java.awt.BorderLayout());
        JPanel texts = transparent(new java.awt.GridLayout(2, 1, 0, 1));
        texts.add(heading(title));
        texts.add(muted(subtitle));
        header.add(texts, java.awt.BorderLayout.WEST);
        if (actions.length > 0) {
            header.add(row(FlowLayout.RIGHT, 6, actions), java.awt.BorderLayout.EAST);
        }
        return header;
    }

    public static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(parent), message, "Cannot continue",
                JOptionPane.WARNING_MESSAGE);
    }

    public static boolean confirm(Component parent, String title, String message) {
        return JOptionPane.showConfirmDialog(SwingUtilities.getWindowAncestor(parent), message, title,
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** Binds a keyboard shortcut that works anywhere inside the given component's window. */
    public static void shortcut(JComponent c, String key, Runnable action) {
        KeyStroke ks = KeyStroke.getKeyStroke(key);
        c.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(ks, key);
        c.getActionMap().put(key, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }

    public static final int ESC = KeyEvent.VK_ESCAPE;
}
