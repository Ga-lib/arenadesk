package dev.galib.arenadesk.ui.theme;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;

/**
 * Hand-made flat theme on top of Swing's Metal look and feel (no external UI library).
 * Standard widgets are styled through UIManager; custom widgets read {@link #palette()} when painting.
 */
public final class Theme {
    private static Palette palette = Palette.LIGHT;
    private static String family = pickFamily();

    private Theme() {
    }

    public static Palette palette() {
        return palette;
    }

    public static boolean isDark() {
        return palette.dark();
    }

    public static void setDark(boolean dark) {
        palette = dark ? Palette.DARK : Palette.LIGHT;
    }

    public static Font font(int style, float size) {
        return new Font(family, style, Math.round(size));
    }

    public static Font body() {
        return font(Font.PLAIN, 13);
    }

    private static String pickFamily() {
        List<String> installed = Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String f : List.of("Segoe UI", "Inter", "SF Pro Text", "DM Sans", "Fira Sans", "Noto Sans", "Ubuntu")) {
            if (installed.contains(f)) {
                return f;
            }
        }
        return Font.SANS_SERIF;
    }

    /** Installs the look and feel for the current palette. Call before creating (or rebuilding) the UI. */
    public static void install() {
        Palette p = palette;
        MetalLookAndFeel.setCurrentTheme(new FlatMetalTheme(p));
        try {
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
        FontUIResource f = new FontUIResource(body());
        for (Object key : UIManager.getLookAndFeelDefaults().keySet().toArray()) {
            if (key.toString().endsWith(".font")) {
                UIManager.put(key, f);
            }
        }
        ColorUIResource bg = c(p.bg());
        ColorUIResource surface = c(p.surface());
        ColorUIResource text = c(p.text());
        ColorUIResource muted = c(p.muted());
        ColorUIResource border = c(p.border());
        ColorUIResource accent = c(p.accent());
        ColorUIResource accentSoft = c(p.accentSoft());

        put("Panel.background", bg);
        put("Label.foreground", text);
        put("Label.disabledForeground", muted);
        put("Viewport.background", surface);
        put("ScrollPane.background", surface);
        put("ScrollPane.border", BorderFactory.createEmptyBorder());
        put("ScrollBarUI", ModernScrollBarUI.class.getName());
        put("ScrollBar.width", 10);

        for (String k : List.of("TextField", "PasswordField", "FormattedTextField", "TextArea")) {
            put(k + ".background", surface);
            put(k + ".inactiveBackground", c(p.surfaceAlt()));
            put(k + ".foreground", text);
            put(k + ".inactiveForeground", muted);
            put(k + ".caretForeground", text);
            put(k + ".selectionBackground", accentSoft);
            put(k + ".selectionForeground", text);
            put(k + ".border", new RoundBorder());
            put(k + ".margin", new javax.swing.plaf.InsetsUIResource(0, 0, 0, 0));
        }
        put("TextArea.border", BorderFactory.createEmptyBorder(6, 8, 6, 8));

        put("ComboBoxUI", FlatComboBoxUI.class.getName());
        put("ComboBox.background", surface);
        put("ComboBox.foreground", text);
        put("ComboBox.selectionBackground", accentSoft);
        put("ComboBox.selectionForeground", text);
        put("ComboBox.disabledBackground", c(p.surfaceAlt()));
        put("ComboBox.disabledForeground", muted);
        put("ComboBox.border", new RoundBorder());
        put("List.background", surface);
        put("List.foreground", text);
        put("List.selectionBackground", accentSoft);
        put("List.selectionForeground", text);
        put("PopupMenu.border", BorderFactory.createLineBorder(p.border()));
        put("PopupMenu.background", surface);

        put("Table.background", surface);
        put("Table.foreground", text);
        put("Table.selectionBackground", accentSoft);
        put("Table.selectionForeground", text);
        put("Table.gridColor", border);
        put("Table.focusCellHighlightBorder", BorderFactory.createEmptyBorder());
        put("TableHeader.background", c(p.surfaceAlt()));
        put("TableHeader.foreground", muted);

        put("CheckBox.background", surface);
        put("CheckBox.foreground", text);
        put("CheckBoxUI", FlatCheckBoxUI.class.getName());
        put("RadioButton.background", surface);
        put("RadioButton.foreground", text);

        put("Button.background", surface);
        put("Button.foreground", text);
        put("Button.select", c(p.surfaceAlt()));
        put("Button.focus", accent);
        put("Button.gradient", null);
        put("Button.border", BorderFactory.createCompoundBorder(new RoundBorder(), BorderFactory.createEmptyBorder(2, 12, 2, 12)));

        put("OptionPane.background", surface);
        put("OptionPane.messageForeground", text);
        put("OptionPane.messageFont", new FontUIResource(font(Font.PLAIN, 14)));
        put("ToolTip.background", c(p.dark() ? p.surfaceAlt() : p.text()));
        put("ToolTip.foreground", c(p.dark() ? p.text() : p.surface()));
        put("ToolTip.border", BorderFactory.createEmptyBorder(6, 9, 6, 9));
        put("Separator.foreground", border);
        put("FileChooser.background", bg);
        put("SplitPane.background", bg);
        put("SplitPane.dividerSize", 8);
        put("SplitPaneDivider.border", BorderFactory.createEmptyBorder());
        put("SplitPane.border", BorderFactory.createEmptyBorder());
    }

    private static void put(String key, Object value) {
        UIManager.put(key, value);
    }

    private static ColorUIResource c(Color color) {
        return new ColorUIResource(color);
    }

    /** Metal theme with flat colours (replaces the default Ocean gradients). */
    private static final class FlatMetalTheme extends DefaultMetalTheme {
        private final Palette p;

        FlatMetalTheme(Palette p) {
            this.p = p;
        }

        @Override
        public String getName() {
            return "ArenaDesk";
        }

        @Override
        protected ColorUIResource getPrimary1() {
            return c(p.accent());
        }

        @Override
        protected ColorUIResource getPrimary2() {
            return c(p.accentSoft());
        }

        @Override
        protected ColorUIResource getPrimary3() {
            return c(p.accentSoft());
        }

        @Override
        protected ColorUIResource getSecondary1() {
            return c(p.border());
        }

        @Override
        protected ColorUIResource getSecondary2() {
            return c(p.border());
        }

        @Override
        protected ColorUIResource getSecondary3() {
            return c(p.bg());
        }

        @Override
        protected ColorUIResource getBlack() {
            return c(p.text());
        }

        @Override
        protected ColorUIResource getWhite() {
            return c(p.surface());
        }

        @Override
        public ColorUIResource getControlTextColor() {
            return c(p.text());
        }

        @Override
        public ColorUIResource getMenuBackground() {
            return c(p.surface());
        }

        @Override
        public FontUIResource getControlTextFont() {
            return new FontUIResource(body());
        }

        @Override
        public FontUIResource getUserTextFont() {
            return new FontUIResource(body());
        }

        @Override
        public FontUIResource getSystemTextFont() {
            return new FontUIResource(body());
        }

        @Override
        public FontUIResource getMenuTextFont() {
            return new FontUIResource(body());
        }

        @Override
        public FontUIResource getWindowTitleFont() {
            return new FontUIResource(font(Font.BOLD, 13));
        }
    }
}
