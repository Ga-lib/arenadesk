package dev.galib.arenadesk.ui.dialogs;

import dev.galib.arenadesk.model.Customer;
import dev.galib.arenadesk.model.MembershipTier;
import dev.galib.arenadesk.ui.Shell;
import dev.galib.arenadesk.ui.components.TextInput;
import dev.galib.arenadesk.ui.components.Ui;
import java.awt.Component;
import javax.swing.JComboBox;

public class CustomerDialog extends FormDialog {
    private final Shell shell;
    private final Customer editing;
    private final TextInput name = new TextInput("e.g. Nadia Karim");
    private final TextInput phone = new TextInput("+880 1711 123456");
    private final TextInput email = new TextInput("Optional");
    private final JComboBox<MembershipTier> tier = new JComboBox<>(MembershipTier.values());
    private Customer result;

    public CustomerDialog(Component owner, Shell shell, Customer editing) {
        super(owner, editing == null ? "New customer" : "Edit customer",
                "Phone numbers must be unique. Members get a discount on every booking.",
                editing == null ? "Add customer" : "Save changes");
        this.shell = shell;
        this.editing = editing;
        if (editing != null) {
            name.setText(editing.fullName());
            phone.setText(editing.phone());
            email.setText(editing.email() == null ? "" : editing.email());
            tier.setSelectedItem(editing.tier());
        }
        tier.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(javax.swing.JList<?> l, Object v, int i, boolean s, boolean f) {
                super.getListCellRendererComponent(l, v, i, s, f);
                if (v instanceof MembershipTier t) {
                    setText(t + (t.discountPercent() > 0 ? "  ·  " + t.discountPercent() + "% off" : ""));
                }
                setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8));
                return this;
            }
        });
        setBody(new Ui.Form().add("Full name", name).add("Phone", phone, 1).add("Email", email, 1)
                .add("Membership", tier).build(), 520);
    }

    @Override
    protected boolean submit() {
        long id = editing == null ? 0 : editing.id();
        result = shell.ctx().customers().save(new Customer(id, name.getText(), phone.getText(), email.getText(),
                (MembershipTier) tier.getSelectedItem(), editing == null ? null : editing.joinedOn()));
        return true;
    }

    public Customer result() {
        return result;
    }
}
