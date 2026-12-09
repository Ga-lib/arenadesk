package dev.galib.arenadesk.ui.theme;

import java.awt.Color;

/** Colour tokens. Every custom component paints from the current palette. */
public record Palette(boolean dark, Color bg, Color surface, Color surfaceAlt, Color border, Color text,
                      Color muted, Color sidebar, Color sidebarText, Color sidebarMuted, Color sidebarActive,
                      Color accent, Color accentHover, Color accentSoft, Color success, Color successSoft,
                      Color warning, Color warningSoft, Color danger, Color dangerSoft, Color info,
                      Color infoSoft) {

    public static final Palette LIGHT = new Palette(false,
            hex("#F4F6FB"), hex("#FFFFFF"), hex("#F8FAFC"), hex("#E3E8F0"), hex("#0F172A"),
            hex("#64748B"), hex("#0F172A"), hex("#E2E8F0"), hex("#8391A7"), hex("#1E293B"),
            hex("#4F46E5"), hex("#4338CA"), hex("#EEF0FF"), hex("#059669"), hex("#E6F7F0"),
            hex("#D97706"), hex("#FEF4E2"), hex("#DC2626"), hex("#FDECEC"), hex("#0284C7"),
            hex("#E5F4FC"));

    public static final Palette DARK = new Palette(true,
            hex("#0B1020"), hex("#131A2B"), hex("#182036"), hex("#243047"), hex("#E6EAF2"),
            hex("#8D9AB3"), hex("#080C18"), hex("#D7DEEA"), hex("#6B7894"), hex("#18213A"),
            hex("#7C74FF"), hex("#8F88FF"), hex("#231F4D"), hex("#34D399"), hex("#0F2E26"),
            hex("#FBBF24"), hex("#332810"), hex("#F87171"), hex("#3A1A1D"), hex("#38BDF8"),
            hex("#0C2A3A"));

    public static Color hex(String s) {
        return Color.decode(s);
    }

    /** Same colour with a new alpha (0-255). */
    public static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), a);
    }

    /** Chart series colours. */
    public Color[] series() {
        return dark
                ? new Color[] {accent, hex("#22D3EE"), hex("#34D399"), hex("#FBBF24"), hex("#F472B6"), hex("#A3E635")}
                : new Color[] {accent, hex("#0891B2"), hex("#059669"), hex("#D97706"), hex("#DB2777"), hex("#65A30D")};
    }
}
