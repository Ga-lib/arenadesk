package dev.galib.arenadesk.ui.components;

import dev.galib.arenadesk.util.CsvExporter;
import java.awt.Component;
import java.awt.print.PrinterException;
import java.io.File;
import java.io.IOException;
import java.text.MessageFormat;
import javax.swing.JFileChooser;
import javax.swing.JTable;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Export and print helpers for table screens. */
public final class FileActions {

    private FileActions() {
    }

    public static void exportCsv(Component parent, JTable table, String baseName) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File(baseName + ".csv"));
        chooser.setFileFilter(new FileNameExtensionFilter("CSV file", "csv"));
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File f = chooser.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".csv")) {
            f = new File(f.getParentFile(), f.getName() + ".csv");
        }
        try {
            CsvExporter.export(table, f.toPath());
            Toast.success(parent, "Exported " + table.getRowCount() + " rows to " + f.getName());
        } catch (IOException ex) {
            Ui.error(parent, "Could not save the file: " + ex.getMessage());
        }
    }

    /** Prints the table; choose "Microsoft Print to PDF" (or similar) to get a PDF. */
    public static void print(Component parent, JTable table, String title) {
        try {
            table.print(JTable.PrintMode.FIT_WIDTH, new MessageFormat(title), new MessageFormat("Page {0}"));
        } catch (PrinterException ex) {
            Ui.error(parent, "Printing failed: " + ex.getMessage());
        }
    }
}
