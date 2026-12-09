package dev.galib.arenadesk.ui.dialogs;

import dev.galib.arenadesk.service.ServiceException;
import dev.galib.arenadesk.repository.DataAccessException;
import dev.galib.arenadesk.ui.components.Button;
import dev.galib.arenadesk.ui.components.Ui;
import dev.galib.arenadesk.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** Modal dialog with a title bar, a body and Cancel / primary buttons. Validation errors show inline. */
public abstract class FormDialog extends JDialog {
    protected final Button primary;
    protected final Button cancel = new Button("Cancel", Button.Kind.SECONDARY);
    private final JLabel error = new JLabel(" ");
    protected final JPanel footer = Ui.transparent(new BorderLayout());

    protected FormDialog(Component owner, String title, String subtitle, String primaryText) {
        super(owner instanceof java.awt.Window w ? w : SwingUtilities.getWindowAncestor(owner), title,
                ModalityType.APPLICATION_MODAL);
        primary = new Button(primaryText, Button.Kind.PRIMARY);
        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(Theme.palette().surface());
        root.setBorder(BorderFactory.createEmptyBorder(22, 26, 20, 26));
        JPanel head = Ui.transparent(new GridLayout(2, 1, 0, 2));
        head.add(Ui.label(title, Font.BOLD, 19, null));
        head.add(Ui.muted(subtitle));
        root.add(head, BorderLayout.NORTH);
        error.setForeground(Theme.palette().danger());
        error.setFont(Theme.font(Font.BOLD, 12.5f));
        footer.add(error, BorderLayout.CENTER);
        footer.add(Ui.row(FlowLayout.RIGHT, 8, cancel, primary), BorderLayout.EAST);
        root.add(footer, BorderLayout.SOUTH);
        setContentPane(root);
        cancel.addActionListener(e -> dispose());
        primary.addActionListener(e -> {
            try {
                error.setText(" ");
                if (submit()) {
                    dispose();
                }
            } catch (ServiceException | DataAccessException ex) {
                error.setText(ex.getMessage());
            } catch (NumberFormatException ex) {
                error.setText("Please enter valid numbers.");
            }
        });
        getRootPane().setDefaultButton(primary);
        Ui.shortcut(root, "ESCAPE", this::dispose);
    }

    /** Adds the body and sizes the dialog. Call at the end of the subclass constructor. */
    protected void setBody(JComponent body, int width) {
        ((JPanel) getContentPane()).add(body, BorderLayout.CENTER);
        pack();
        setSize(Math.max(width, getWidth()), getHeight());
        setLocationRelativeTo(getOwner());
    }

    protected void showError(String message) {
        error.setText(message);
    }

    /** Saves the form. Returns true to close the dialog. Throw ServiceException for validation errors. */
    protected abstract boolean submit();
}
