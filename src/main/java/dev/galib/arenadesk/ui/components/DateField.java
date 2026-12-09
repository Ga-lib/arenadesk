package dev.galib.arenadesk.ui.components;

import dev.galib.arenadesk.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Date chooser with previous/next day buttons and a "Today" shortcut. Keyboard: arrows via buttons. */
public class DateField extends JPanel {
    private static final DateTimeFormatter LABEL = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.US);
    private final JLabel text = new JLabel("", SwingConstants.CENTER);
    private final List<Consumer<LocalDate>> listeners = new ArrayList<>();
    private final LocalDate today;
    private LocalDate value;

    public DateField(LocalDate initial, LocalDate today, boolean showToday) {
        super(new BorderLayout(4, 0));
        this.today = today;
        setOpaque(false);
        Button prev = Button.iconOnly(Icons.CHEVRON_LEFT, "Previous day");
        Button next = Button.iconOnly(Icons.CHEVRON_RIGHT, "Next day");
        prev.addActionListener(e -> setDate(value.minusDays(1)));
        next.addActionListener(e -> setDate(value.plusDays(1)));
        text.setFont(Theme.font(Font.BOLD, 13));
        text.setPreferredSize(new java.awt.Dimension(220, 36));
        add(prev, BorderLayout.WEST);
        add(text, BorderLayout.CENTER);
        JPanel right = Ui.transparent(new BorderLayout(4, 0));
        right.add(next, BorderLayout.WEST);
        if (showToday) {
            Button todayBtn = new Button("Today", Button.Kind.SECONDARY);
            todayBtn.addActionListener(e -> setDate(today));
            right.add(todayBtn, BorderLayout.EAST);
        }
        add(right, BorderLayout.EAST);
        setDate(initial);
    }

    public LocalDate getDate() {
        return value;
    }

    public final void setDate(LocalDate d) {
        if (d == null || d.equals(value)) {
            return;
        }
        value = d;
        String suffix = d.equals(today) ? "  ·  Today" : d.equals(today.plusDays(1)) ? "  ·  Tomorrow" : "";
        text.setText(d.format(LABEL) + suffix);
        listeners.forEach(l -> l.accept(d));
    }

    public void onChange(Consumer<LocalDate> l) {
        listeners.add(l);
    }

    /** Parses yyyy-MM-dd; returns null when invalid. */
    public static LocalDate parse(String s) {
        try {
            return LocalDate.parse(s.trim());
        } catch (DateTimeParseException | NullPointerException ex) {
            return null;
        }
    }
}
