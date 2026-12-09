package dev.galib.arenadesk.ui.dialogs;

import dev.galib.arenadesk.model.Facility;
import dev.galib.arenadesk.ui.Shell;
import dev.galib.arenadesk.ui.components.TextInput;
import dev.galib.arenadesk.ui.components.Ui;
import java.awt.Component;
import java.time.LocalTime;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;

public class FacilityDialog extends FormDialog {
    private static final String[] TYPES = {"Football", "Tennis", "Badminton", "Basketball", "Swimming", "Squash",
        "Fitness studio", "Cricket nets", "Padel"};
    private final Shell shell;
    private final Facility editing;
    private final TextInput name = new TextInput("e.g. Court C");
    private final JComboBox<String> type = new JComboBox<>(TYPES);
    private final TextInput capacity = new TextInput("People");
    private final TextInput rate = new TextInput("Per hour");
    private final JComboBox<LocalTime> opens = new JComboBox<>();
    private final JComboBox<LocalTime> closes = new JComboBox<>();
    private final JCheckBox active = new JCheckBox("Open for bookings", true);
    private Facility result;

    public FacilityDialog(Component owner, Shell shell, Facility editing) {
        super(owner, editing == null ? "New facility" : "Edit " + editing.name(),
                "Rates apply to new bookings only; existing bookings keep their price.",
                editing == null ? "Add facility" : "Save changes");
        this.shell = shell;
        this.editing = editing;
        type.setEditable(true);
        active.setOpaque(false);
        for (int h = 0; h < 24; h++) {
            opens.addItem(LocalTime.of(h, 0));
            closes.addItem(LocalTime.of(h, 0));
        }
        closes.addItem(LocalTime.of(23, 59));
        opens.setSelectedItem(LocalTime.of(6, 0));
        closes.setSelectedItem(LocalTime.of(22, 0));
        if (editing != null) {
            name.setText(editing.name());
            type.setSelectedItem(editing.type());
            capacity.setText(String.valueOf(editing.capacity()));
            rate.setText(String.valueOf(editing.hourlyRate()));
            opens.setSelectedItem(editing.opensAt());
            closes.setSelectedItem(editing.closesAt());
            active.setSelected(editing.active());
        }
        setBody(new Ui.Form().add("Name", name, 1).add("Type", type, 1).add("Capacity", capacity, 1)
                .add("Hourly rate", rate, 1).add("Opens at", opens, 1).add("Closes at", closes, 1)
                .add("Status", active).build(), 540);
    }

    @Override
    protected boolean submit() {
        result = shell.ctx().facilities().save(new Facility(editing == null ? 0 : editing.id(), name.getText(),
                String.valueOf(type.getSelectedItem()), Integer.parseInt(capacity.getText().trim()),
                Double.parseDouble(rate.getText().trim()), active.isSelected(),
                (LocalTime) opens.getSelectedItem(), (LocalTime) closes.getSelectedItem()));
        return true;
    }

    public Facility result() {
        return result;
    }
}
