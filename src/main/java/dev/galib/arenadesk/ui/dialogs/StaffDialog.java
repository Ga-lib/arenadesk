package dev.galib.arenadesk.ui.dialogs;

import dev.galib.arenadesk.model.Role;
import dev.galib.arenadesk.model.StaffUser;
import dev.galib.arenadesk.ui.Shell;
import dev.galib.arenadesk.ui.components.TextInput;
import dev.galib.arenadesk.ui.components.Ui;
import dev.galib.arenadesk.ui.theme.Theme;
import java.awt.Component;
import java.awt.Font;
import java.util.Arrays;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JPasswordField;

public class StaffDialog extends FormDialog {
    private final Shell shell;
    private final StaffUser editing;
    private final TextInput username = new TextInput("letters, digits, . or _");
    private final TextInput fullName = new TextInput("Full name");
    private final TextInput phone = new TextInput("Phone");
    private final JComboBox<Role> role = new JComboBox<>(Role.values());
    private final JPasswordField password = new JPasswordField();
    private final JCheckBox active = new JCheckBox("Account can sign in", true);
    private StaffUser result;

    public StaffDialog(Component owner, Shell shell, StaffUser editing) {
        super(owner, editing == null ? "New staff account" : "Edit " + editing.username(),
                editing == null ? "Passwords are stored as salted PBKDF2 hashes."
                        : "Leave the password empty to keep the current one.",
                editing == null ? "Create account" : "Save changes");
        this.shell = shell;
        this.editing = editing;
        password.setFont(Theme.font(Font.PLAIN, 13));
        active.setOpaque(false);
        if (editing != null) {
            username.setText(editing.username());
            fullName.setText(editing.fullName());
            phone.setText(editing.phone());
            role.setSelectedItem(editing.role());
            active.setSelected(editing.active());
        }
        setBody(new Ui.Form().add("Username", username, 1).add("Role", role, 1).add("Full name", fullName, 1)
                .add("Phone", phone, 1).add(editing == null ? "Password (min 8)" : "New password", password)
                .add("Status", active).build(), 540);
    }

    @Override
    protected boolean submit() {
        char[] pw = password.getPassword();
        try {
            result = shell.ctx().staff().save(shell.user(), new StaffUser(editing == null ? 0 : editing.id(),
                    username.getText().trim(), null, fullName.getText().trim(), phone.getText().trim(),
                    (Role) role.getSelectedItem(), active.isSelected()), pw);
        } finally {
            Arrays.fill(pw, '\0');
        }
        return true;
    }

    public StaffUser result() {
        return result;
    }
}
