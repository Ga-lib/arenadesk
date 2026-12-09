package dev.galib.arenadesk.ui.views;

import dev.galib.arenadesk.ui.Shell;
import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/** Base class for a page in the main window. */
public abstract class View extends JPanel {
    protected final Shell shell;

    protected View(Shell shell) {
        super(new BorderLayout());
        this.shell = shell;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(26, 30, 26, 30));
    }

    /** Reloads the data shown on this page. */
    public abstract void refresh();
}
