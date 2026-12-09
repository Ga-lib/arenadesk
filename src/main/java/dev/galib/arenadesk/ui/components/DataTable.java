package dev.galib.arenadesk.ui.components;

import dev.galib.arenadesk.model.BookingStatus;
import dev.galib.arenadesk.model.PaymentStatus;
import dev.galib.arenadesk.ui.theme.Palette;
import dev.galib.arenadesk.ui.theme.Theme;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableRowSorter;

/** Styled, sortable, filterable JTable with renderers for money, dates, statuses and percentages. */
public class DataTable<T> extends JTable {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("EEE d MMM", Locale.US);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private final ListTableModel<T> model;
    private final TableRowSorter<ListTableModel<T>> sorter;
    private String emptyText = "Nothing to show yet";
    private int hoverRow = -1;

    public DataTable(ListTableModel<T> model) {
        super(model);
        this.model = model;
        this.sorter = new TableRowSorter<>(model);
        setRowSorter(sorter);
        setRowHeight(42);
        setShowVerticalLines(false);
        setShowHorizontalLines(true);
        setIntercellSpacing(new Dimension(0, 1));
        setFillsViewportHeight(true);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setAutoCreateRowSorter(false);
        setFont(Theme.font(Font.PLAIN, 13));
        setBorder(BorderFactory.createEmptyBorder());

        JTableHeader header = getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 38));
        header.setDefaultRenderer(new HeaderRenderer());

        CellRenderer cell = new CellRenderer();
        setDefaultRenderer(Object.class, cell);
        setDefaultRenderer(String.class, cell);
        setDefaultRenderer(Integer.class, cell);
        setDefaultRenderer(Long.class, cell);
        setDefaultRenderer(Double.class, cell);
        setDefaultRenderer(Money.class, cell);
        setDefaultRenderer(LocalDate.class, cell);
        setDefaultRenderer(LocalTime.class, cell);
        BadgeRenderer badge = new BadgeRenderer();
        setDefaultRenderer(BookingStatus.class, badge);
        setDefaultRenderer(PaymentStatus.class, badge);
        setDefaultRenderer(Boolean.class, badge);
        setDefaultRenderer(Percent.class, new PercentRenderer());

        MouseAdapter hover = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int r = rowAtPoint(e.getPoint());
                if (r != hoverRow) {
                    hoverRow = r;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hoverRow = -1;
                repaint();
            }
        };
        addMouseListener(hover);
        addMouseMotionListener(hover);
    }

    public ListTableModel<T> model() {
        return model;
    }

    public void setEmptyText(String text) {
        this.emptyText = text;
    }

    public T selected() {
        int r = getSelectedRow();
        return r < 0 ? null : model.row(convertRowIndexToModel(r));
    }

    /** Runs the action when a row is double-clicked or Enter is pressed. */
    public void onOpen(Consumer<T> action) {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && selected() != null) {
                    action.accept(selected());
                }
            }
        });
        Ui.shortcut(this, "ENTER", () -> {
            if (selected() != null && hasFocus()) {
                action.accept(selected());
            }
        });
    }

    /** Case-insensitive text filter across all columns. */
    public void filter(String text) {
        if (text == null || text.isBlank()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(text.trim())));
        }
    }

    public void setColumnWidths(int... widths) {
        for (int i = 0; i < widths.length && i < getColumnCount(); i++) {
            if (widths[i] > 0) {
                getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getRowCount() == 0) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(Theme.font(Font.PLAIN, 14));
            g2.setColor(Theme.palette().muted());
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(emptyText, (getWidth() - fm.stringWidth(emptyText)) / 2, 60);
            g2.dispose();
        }
    }

    private Color rowBackground(int row, boolean selected) {
        Palette p = Theme.palette();
        if (selected) {
            return p.accentSoft();
        }
        if (row == hoverRow) {
            return p.surfaceAlt();
        }
        return p.surface();
    }

    private static final class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            super.getTableCellRendererComponent(t, v, false, false, r, c);
            Palette p = Theme.palette();
            setText(v == null ? "" : v.toString().toUpperCase(Locale.ROOT));
            setFont(Theme.font(Font.BOLD, 11));
            setForeground(p.muted());
            setBackground(p.surfaceAlt());
            setOpaque(true);
            Class<?> type = t.getColumnClass(c);
            setHorizontalAlignment(type == Money.class || type == Integer.class || type == Double.class
                    ? SwingConstants.RIGHT : SwingConstants.LEFT);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, p.border()),
                    BorderFactory.createEmptyBorder(0, 14, 0, 14)));
            return this;
        }
    }

    private final class CellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            super.getTableCellRendererComponent(t, v, s, false, r, c);
            Palette p = Theme.palette();
            setBackground(rowBackground(r, s));
            setForeground(p.text());
            setFont(Theme.font(c == 0 ? Font.BOLD : Font.PLAIN, 13));
            setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
            setHorizontalAlignment(SwingConstants.LEFT);
            if (v instanceof LocalDate d) {
                setText(d.format(DATE));
            } else if (v instanceof LocalTime tm) {
                setText(tm.format(TIME));
            } else if (v instanceof Money m) {
                setText(m.toString());
                setHorizontalAlignment(SwingConstants.RIGHT);
            } else if (v instanceof Number) {
                setHorizontalAlignment(SwingConstants.RIGHT);
            } else if (v == null) {
                setText("—");
                setForeground(p.muted());
            }
            return this;
        }
    }

    private final class BadgeRenderer implements TableCellRenderer {
        private final Badge badge = new Badge();
        private final JComponent wrap = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(getBackground());
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        BadgeRenderer() {
            wrap.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 12, 9));
            wrap.add(badge);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            String text = v instanceof Boolean b ? (b ? "Active" : "Inactive") : String.valueOf(v);
            badge.set(text, Badge.toneOf(v));
            wrap.setBackground(rowBackground(r, s));
            return wrap;
        }
    }

    private final class PercentRenderer extends JLabel implements TableCellRenderer {
        private double value;
        private Color bg;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            value = v instanceof Percent pc ? pc.value() : 0;
            bg = rowBackground(r, s);
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Palette p = Theme.palette();
            g2.setColor(bg);
            g2.fillRect(0, 0, getWidth(), getHeight());
            int barW = Math.max(40, getWidth() - 80);
            int y = getHeight() / 2 - 4;
            g2.setColor(p.dark() ? p.surfaceAlt() : p.bg());
            g2.fillRoundRect(14, y, barW, 8, 8, 8);
            g2.setColor(value >= 50 ? p.success() : value >= 20 ? p.accent() : p.warning());
            g2.fillRoundRect(14, y, (int) (barW * Math.min(100, value) / 100), 8, 8, 8);
            g2.setColor(p.text());
            g2.setFont(Theme.font(Font.BOLD, 12));
            g2.drawString(String.format("%.0f%%", value), 22 + barW, y + 8);
            g2.dispose();
        }
    }
}
