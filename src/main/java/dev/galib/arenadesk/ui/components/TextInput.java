package dev.galib.arenadesk.ui.components;

import dev.galib.arenadesk.ui.theme.Theme;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.function.Consumer;
import javax.swing.Icon;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** Text field with placeholder text and an optional leading icon. */
public class TextInput extends JTextField {
    private final String placeholder;
    private final Icon icon;

    public TextInput(String placeholder) {
        this(placeholder, null);
    }

    public TextInput(String placeholder, Icons.Painter iconPainter) {
        this.placeholder = placeholder;
        this.icon = iconPainter == null ? null : Icons.of(iconPainter, 16, () -> Theme.palette().muted());
        setFont(Theme.font(Font.PLAIN, 13));
        getAccessibleContext().setAccessibleName(placeholder);
    }

    public static TextInput search(String placeholder) {
        TextInput t = new TextInput(placeholder, Icons.SEARCH);
        t.setColumns(22);
        return t;
    }

    /** Calls the listener with the new text on every change. */
    public void onChange(Consumer<String> listener) {
        getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                listener.accept(getText());
            }

            public void removeUpdate(DocumentEvent e) {
                listener.accept(getText());
            }

            public void changedUpdate(DocumentEvent e) {
                listener.accept(getText());
            }
        });
    }

    @Override
    public Insets getInsets() {
        Insets i = super.getInsets();
        if (icon != null) {
            i.left += 24;
        }
        return i;
    }

    @Override
    public java.awt.Dimension getPreferredSize() {
        java.awt.Dimension d = super.getPreferredSize();
        d.height = Math.max(d.height, 38);
        return d;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (icon != null) {
            icon.paintIcon(this, g2, 12, (getHeight() - 16) / 2);
        }
        if (getText().isEmpty() && placeholder != null) {
            g2.setColor(Theme.palette().muted());
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            Insets in = getInsets();
            g2.drawString(placeholder, in.left, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
        }
        g2.dispose();
    }
}
