package dev.galib.arenadesk.ui.views;

import dev.galib.arenadesk.model.Role;
import dev.galib.arenadesk.model.StaffUser;
import dev.galib.arenadesk.ui.Shell;
import dev.galib.arenadesk.ui.components.Button;
import dev.galib.arenadesk.ui.components.Card;
import dev.galib.arenadesk.ui.components.DataTable;
import dev.galib.arenadesk.ui.components.Icons;
import dev.galib.arenadesk.ui.components.ListTableModel;
import dev.galib.arenadesk.ui.components.Toast;
import dev.galib.arenadesk.ui.components.Ui;
import dev.galib.arenadesk.ui.dialogs.StaffDialog;
import java.awt.BorderLayout;

/** Admin-only list of staff accounts. */
public class StaffView extends View {
    private final ListTableModel<StaffUser> model = new ListTableModel<>(
            ListTableModel.col("Name", String.class, StaffUser::fullName),
            ListTableModel.col("Username", String.class, StaffUser::username),
            ListTableModel.col("Role", Role.class, StaffUser::role),
            ListTableModel.col("Phone", String.class, StaffUser::phone),
            ListTableModel.col("Status", Boolean.class, StaffUser::active));
    private final DataTable<StaffUser> table = new DataTable<>(model);

    public StaffView(Shell shell) {
        super(shell);
        Button edit = new Button("Edit", Button.Kind.SECONDARY, Icons.EDIT);
        edit.addActionListener(e -> {
            if (table.selected() != null) {
                open(table.selected());
            }
        });
        Button add = new Button("New account", Button.Kind.PRIMARY, Icons.PLUS);
        add.addActionListener(e -> open(null));
        add(Ui.pageHeader("Staff accounts", "Admins manage facilities, reports and staff. Front desk handles bookings.",
                edit, add), BorderLayout.NORTH);
        Card card = new Card(new BorderLayout(), 16);
        card.add(Ui.scroll(table));
        add(card, BorderLayout.CENTER);
        table.onOpen(this::open);
        table.setColumnWidths(200, 150, 120, 170, 120);
    }

    private void open(StaffUser u) {
        StaffDialog d = new StaffDialog(this, shell, u);
        d.setVisible(true);
        if (d.result() != null) {
            refresh();
            Toast.success(this, u == null ? "Account created" : "Account updated");
        }
    }

    @Override
    public void refresh() {
        model.setRows(shell.ctx().staff().all());
    }
}
