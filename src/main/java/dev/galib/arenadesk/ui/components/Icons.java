package dev.galib.arenadesk.ui.components;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Supplier;
import javax.swing.Icon;

/** Line icons drawn with Java2D on a 24x24 grid, so they stay sharp at any size and need no image files. */
public final class Icons {

    private Icons() {
    }

    @FunctionalInterface
    public interface Painter {
        void paint(Graphics2D g);
    }

    /** Icon in a fixed colour, or in a colour that is looked up each time it is painted. */
    public static Icon of(Painter painter, int size, Supplier<Color> color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.translate(x, y);
                double s = size / 24.0;
                g2.scale(s, s);
                g2.setColor(color.get());
                g2.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                painter.paint(g2);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }

    public static final Painter DASHBOARD = g -> {
        g.draw(new RoundRectangle2D.Double(3, 3, 8, 9, 2.5, 2.5));
        g.draw(new RoundRectangle2D.Double(13, 3, 8, 5, 2.5, 2.5));
        g.draw(new RoundRectangle2D.Double(13, 10, 8, 11, 2.5, 2.5));
        g.draw(new RoundRectangle2D.Double(3, 14, 8, 7, 2.5, 2.5));
    };

    public static final Painter CALENDAR = g -> {
        g.draw(new RoundRectangle2D.Double(3, 5, 18, 16, 4, 4));
        g.draw(new Line2D.Double(3, 10, 21, 10));
        g.draw(new Line2D.Double(8, 3, 8, 7));
        g.draw(new Line2D.Double(16, 3, 16, 7));
        g.fill(new Ellipse2D.Double(7, 13, 2.4, 2.4));
        g.fill(new Ellipse2D.Double(11, 13, 2.4, 2.4));
        g.fill(new Ellipse2D.Double(15, 13, 2.4, 2.4));
        g.fill(new Ellipse2D.Double(7, 17, 2.4, 2.4));
    };

    public static final Painter TICKET = g -> {
        Path2D p = new Path2D.Double();
        p.moveTo(3, 7);
        p.lineTo(21, 7);
        p.lineTo(21, 10);
        p.curveTo(19.3, 10, 19.3, 14, 21, 14);
        p.lineTo(21, 17);
        p.lineTo(3, 17);
        p.lineTo(3, 14);
        p.curveTo(4.7, 14, 4.7, 10, 3, 10);
        p.closePath();
        g.draw(p);
        g.draw(new Line2D.Double(14, 8.5, 14, 9.5));
        g.draw(new Line2D.Double(14, 11.5, 14, 12.5));
        g.draw(new Line2D.Double(14, 14.5, 14, 15.5));
    };

    public static final Painter BUILDING = g -> {
        g.draw(new Line2D.Double(3, 21, 21, 21));
        Path2D roof = new Path2D.Double();
        roof.moveTo(4, 9);
        roof.lineTo(12, 3.5);
        roof.lineTo(20, 9);
        g.draw(roof);
        g.draw(new Line2D.Double(6, 10, 6, 18));
        g.draw(new Line2D.Double(10, 10, 10, 18));
        g.draw(new Line2D.Double(14, 10, 14, 18));
        g.draw(new Line2D.Double(18, 10, 18, 18));
    };

    public static final Painter USERS = g -> {
        g.draw(new Ellipse2D.Double(5.5, 4, 7, 7));
        g.draw(new Arc2D.Double(2.5, 13.5, 13, 12, 0, 180, Arc2D.OPEN));
        g.draw(new Arc2D.Double(13.5, 4.5, 6, 6, -90, 220, Arc2D.OPEN));
        g.draw(new Arc2D.Double(15, 13.5, 7, 12, 0, 120, Arc2D.OPEN));
    };

    public static final Painter SHIELD = g -> {
        Path2D p = new Path2D.Double();
        p.moveTo(12, 3);
        p.lineTo(20, 6);
        p.curveTo(20, 13, 17, 18, 12, 21);
        p.curveTo(7, 18, 4, 13, 4, 6);
        p.closePath();
        g.draw(p);
        Path2D t = new Path2D.Double();
        t.moveTo(8.5, 12);
        t.lineTo(11, 14.5);
        t.lineTo(15.5, 9.5);
        g.draw(t);
    };

    public static final Painter CHART = g -> {
        g.draw(new Line2D.Double(4, 20, 20, 20));
        g.draw(new RoundRectangle2D.Double(5.5, 12, 3, 6, 1.5, 1.5));
        g.draw(new RoundRectangle2D.Double(10.5, 7, 3, 11, 1.5, 1.5));
        g.draw(new RoundRectangle2D.Double(15.5, 4, 3, 14, 1.5, 1.5));
    };

    public static final Painter LOGOUT = g -> {
        Path2D p = new Path2D.Double();
        p.moveTo(10, 4);
        p.lineTo(5, 4);
        p.lineTo(5, 20);
        p.lineTo(10, 20);
        g.draw(p);
        g.draw(new Line2D.Double(10, 12, 20, 12));
        Path2D a = new Path2D.Double();
        a.moveTo(16, 8);
        a.lineTo(20, 12);
        a.lineTo(16, 16);
        g.draw(a);
    };

    public static final Painter MOON = g -> {
        Path2D p = new Path2D.Double();
        p.moveTo(20, 14.5);
        p.curveTo(15, 17, 8, 13, 9.5, 4);
        p.curveTo(4, 6, 2.5, 14, 7.5, 18.5);
        p.curveTo(12, 22, 18, 19.5, 20, 14.5);
        p.closePath();
        g.draw(p);
    };

    public static final Painter SUN = g -> {
        g.draw(new Ellipse2D.Double(8, 8, 8, 8));
        for (int i = 0; i < 8; i++) {
            double a = Math.PI / 4 * i;
            g.draw(new Line2D.Double(12 + Math.cos(a) * 7, 12 + Math.sin(a) * 7,
                    12 + Math.cos(a) * 9.5, 12 + Math.sin(a) * 9.5));
        }
    };

    public static final Painter PLUS = g -> {
        g.draw(new Line2D.Double(12, 5, 12, 19));
        g.draw(new Line2D.Double(5, 12, 19, 12));
    };

    public static final Painter SEARCH = g -> {
        g.draw(new Ellipse2D.Double(4, 4, 12, 12));
        g.draw(new Line2D.Double(14.5, 14.5, 20, 20));
    };

    public static final Painter DOWNLOAD = g -> {
        g.draw(new Line2D.Double(12, 4, 12, 15));
        Path2D a = new Path2D.Double();
        a.moveTo(7.5, 10.5);
        a.lineTo(12, 15);
        a.lineTo(16.5, 10.5);
        g.draw(a);
        Path2D b = new Path2D.Double();
        b.moveTo(4, 16);
        b.lineTo(4, 20);
        b.lineTo(20, 20);
        b.lineTo(20, 16);
        g.draw(b);
    };

    public static final Painter PRINTER = g -> {
        g.draw(new RoundRectangle2D.Double(3, 9, 18, 8, 3, 3));
        Path2D top = new Path2D.Double();
        top.moveTo(7, 9);
        top.lineTo(7, 3.5);
        top.lineTo(17, 3.5);
        top.lineTo(17, 9);
        g.draw(top);
        g.draw(new RoundRectangle2D.Double(7, 14, 10, 7, 1, 1));
    };

    public static final Painter CHEVRON_LEFT = g -> {
        Path2D p = new Path2D.Double();
        p.moveTo(14.5, 6);
        p.lineTo(8.5, 12);
        p.lineTo(14.5, 18);
        g.draw(p);
    };

    public static final Painter CHEVRON_RIGHT = g -> {
        Path2D p = new Path2D.Double();
        p.moveTo(9.5, 6);
        p.lineTo(15.5, 12);
        p.lineTo(9.5, 18);
        g.draw(p);
    };

    public static final Painter EDIT = g -> {
        Path2D p = new Path2D.Double();
        p.moveTo(4, 20);
        p.lineTo(4.8, 15.8);
        p.lineTo(15.5, 5);
        p.lineTo(19, 8.5);
        p.lineTo(8.2, 19.2);
        p.closePath();
        g.draw(p);
        g.draw(new Line2D.Double(13, 7.5, 16.5, 11));
    };

    public static final Painter TRASH = g -> {
        g.draw(new Line2D.Double(4, 7, 20, 7));
        Path2D can = new Path2D.Double();
        can.moveTo(6, 7);
        can.lineTo(7, 20);
        can.lineTo(17, 20);
        can.lineTo(18, 7);
        g.draw(can);
        Path2D lid = new Path2D.Double();
        lid.moveTo(9, 7);
        lid.lineTo(9.5, 4);
        lid.lineTo(14.5, 4);
        lid.lineTo(15, 7);
        g.draw(lid);
    };

    public static final Painter CHECK = g -> {
        Path2D p = new Path2D.Double();
        p.moveTo(5, 12.5);
        p.lineTo(10, 17.5);
        p.lineTo(19, 7);
        g.draw(p);
    };

    public static final Painter X = g -> {
        g.draw(new Line2D.Double(6, 6, 18, 18));
        g.draw(new Line2D.Double(18, 6, 6, 18));
    };

    public static final Painter WALLET = g -> {
        g.draw(new RoundRectangle2D.Double(3, 6, 18, 14, 4, 4));
        Path2D flap = new Path2D.Double();
        flap.moveTo(5, 6);
        flap.lineTo(15, 3);
        flap.lineTo(16, 6);
        g.draw(flap);
        g.draw(new RoundRectangle2D.Double(14, 11, 7, 5, 2, 2));
    };

    public static final Painter CLOCK = g -> {
        g.draw(new Ellipse2D.Double(3, 3, 18, 18));
        Path2D h = new Path2D.Double();
        h.moveTo(12, 7);
        h.lineTo(12, 12);
        h.lineTo(15.5, 14);
        g.draw(h);
    };

    public static final Painter TREND = g -> {
        Path2D p = new Path2D.Double();
        p.moveTo(3, 17);
        p.lineTo(9, 11);
        p.lineTo(13, 15);
        p.lineTo(21, 7);
        g.draw(p);
        Path2D a = new Path2D.Double();
        a.moveTo(15.5, 7);
        a.lineTo(21, 7);
        a.lineTo(21, 12.5);
        g.draw(a);
    };

    /** The app logo: a stylised stadium on a rounded square. */
    public static final Painter LOGO = g -> {
        Color c = g.getColor();
        g.fill(new RoundRectangle2D.Double(0, 0, 24, 24, 8, 8));
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Ellipse2D.Double(5, 7, 14, 10));
        g.draw(new Line2D.Double(12, 7, 12, 17));
        g.draw(new Ellipse2D.Double(10, 10, 4, 4));
        g.setColor(c);
    };
}
