package dev.galib.arenadesk.ui.components;

import dev.galib.arenadesk.ui.theme.Palette;
import dev.galib.arenadesk.ui.theme.Theme;
import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.util.List;
import java.util.function.DoubleFunction;
import javax.swing.JComponent;

/** Smooth area chart with hover read-out. Labels are drawn every few points to avoid crowding. */
public class AreaChart extends JComponent {
    private final List<String> labels;
    private final double[] values;
    private final DoubleFunction<String> format;
    private int hover = -1;

    public AreaChart(List<String> labels, double[] values, DoubleFunction<String> format) {
        this.labels = labels;
        this.values = values;
        this.format = format;
        setPreferredSize(new Dimension(500, 240));
        MouseAdapter m = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int i = indexAt(e.getX());
                if (i != hover) {
                    hover = i;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = -1;
                repaint();
            }
        };
        addMouseMotionListener(m);
        addMouseListener(m);
    }

    private static final int LEFT = 52;
    private static final int RIGHT = 12;
    private static final int TOP = 14;
    private static final int BOTTOM = 28;

    private int indexAt(int x) {
        if (values.length < 2) {
            return -1;
        }
        double step = (getWidth() - LEFT - RIGHT) / (double) (values.length - 1);
        int i = (int) Math.round((x - LEFT) / step);
        return i < 0 || i >= values.length ? -1 : i;
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (values.length < 2) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        Palette p = Theme.palette();
        int w = getWidth() - LEFT - RIGHT;
        int h = getHeight() - TOP - BOTTOM;
        double max = 0;
        for (double v : values) {
            max = Math.max(max, v);
        }
        max = niceMax(max);

        g2.setFont(Theme.font(Font.PLAIN, 11));
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i <= 4; i++) {
            int y = TOP + h - (int) (h * i / 4.0);
            g2.setColor(p.border());
            g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1f, new float[] {3, 4}, 0));
            g2.drawLine(LEFT, y, LEFT + w, y);
            g2.setColor(p.muted());
            String t = format.apply(max * i / 4);
            g2.drawString(t, LEFT - 8 - fm.stringWidth(t), y + 4);
        }

        double step = w / (double) (values.length - 1);
        double[] xs = new double[values.length];
        double[] ys = new double[values.length];
        for (int i = 0; i < values.length; i++) {
            xs[i] = LEFT + i * step;
            ys[i] = TOP + h - (max == 0 ? 0 : values[i] / max * h);
        }
        Path2D line = new Path2D.Double();
        line.moveTo(xs[0], ys[0]);
        for (int i = 1; i < values.length; i++) {
            double cx = (xs[i - 1] + xs[i]) / 2;
            line.curveTo(cx, ys[i - 1], cx, ys[i], xs[i], ys[i]);
        }
        Path2D area = new Path2D.Double(line);
        area.lineTo(xs[xs.length - 1], TOP + h);
        area.lineTo(xs[0], TOP + h);
        area.closePath();
        g2.setPaint(new GradientPaint(0, TOP, Palette.alpha(p.accent(), p.dark() ? 90 : 70), 0, TOP + h,
                Palette.alpha(p.accent(), 0)));
        g2.fill(area);
        g2.setColor(p.accent());
        g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(line);

        g2.setColor(p.muted());
        int every = Math.max(1, values.length / 7);
        for (int i = 0; i < values.length; i += every) {
            String t = labels.get(i);
            g2.drawString(t, (int) xs[i] - fm.stringWidth(t) / 2, getHeight() - 8);
        }

        if (hover >= 0) {
            g2.setColor(Palette.alpha(p.accent(), 80));
            g2.setStroke(new BasicStroke(1f));
            g2.drawLine((int) xs[hover], TOP, (int) xs[hover], TOP + h);
            g2.setColor(p.surface());
            g2.fill(new Ellipse2D.Double(xs[hover] - 6, ys[hover] - 6, 12, 12));
            g2.setColor(p.accent());
            g2.setStroke(new BasicStroke(3f));
            g2.draw(new Ellipse2D.Double(xs[hover] - 5, ys[hover] - 5, 10, 10));
            String tip = labels.get(hover) + "  " + format.apply(values[hover]);
            g2.setFont(Theme.font(Font.BOLD, 12));
            FontMetrics bf = g2.getFontMetrics();
            int tw = bf.stringWidth(tip) + 20;
            int tx = (int) Math.min(Math.max(xs[hover] - tw / 2.0, LEFT), LEFT + w - tw);
            int ty = (int) Math.max(TOP, ys[hover] - 40);
            g2.setColor(p.dark() ? p.surfaceAlt() : p.text());
            g2.fillRoundRect(tx, ty, tw, 26, 10, 10);
            g2.setColor(p.dark() ? p.text() : p.surface());
            g2.drawString(tip, tx + 10, ty + 17);
        }
        g2.dispose();
    }

    static double niceMax(double max) {
        if (max <= 0) {
            return 10;
        }
        double mag = Math.pow(10, Math.floor(Math.log10(max)));
        for (double m : new double[] {1, 2, 2.5, 5, 10}) {
            if (m * mag >= max * 1.05) {
                return m * mag;
            }
        }
        return 10 * mag;
    }
}
