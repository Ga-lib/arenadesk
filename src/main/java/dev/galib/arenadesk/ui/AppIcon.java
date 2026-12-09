package dev.galib.arenadesk.ui;

import dev.galib.arenadesk.ui.components.Icons;
import dev.galib.arenadesk.ui.theme.Palette;
import java.awt.Image;
import java.awt.image.BufferedImage;

/** Window icon generated from the vector logo. */
final class AppIcon {
    private AppIcon() {
    }

    static Image image() {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g = img.createGraphics();
        Icons.of(Icons.LOGO, 64, () -> Palette.LIGHT.accent()).paintIcon(null, g, 0, 0);
        g.dispose();
        return img;
    }
}
