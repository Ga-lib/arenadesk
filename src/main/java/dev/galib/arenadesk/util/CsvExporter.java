package dev.galib.arenadesk.util;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.swing.JTable;

/** Writes RFC 4180 CSV (UTF-8 with BOM so Excel opens it correctly). */
public final class CsvExporter {

    private CsvExporter() {
    }

    /** Exports what the table currently shows (respecting sorting and filtering). */
    public static void export(JTable table, Path file) throws IOException {
        try (Writer w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            w.write('﻿');
            int cols = table.getColumnCount();
            String[] header = new String[cols];
            for (int c = 0; c < cols; c++) {
                header[c] = table.getColumnName(c);
            }
            w.write(line(List.of(header)));
            for (int r = 0; r < table.getRowCount(); r++) {
                String[] cells = new String[cols];
                for (int c = 0; c < cols; c++) {
                    Object v = table.getValueAt(r, c);
                    cells[c] = v == null ? "" : v.toString();
                }
                w.write(line(List.of(cells)));
            }
        }
    }

    static String line(List<String> cells) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cells.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(escape(cells.get(i)));
        }
        return sb.append("\r\n").toString();
    }

    static String escape(String s) {
        if (s == null) {
            return "";
        }
        // neutralise spreadsheet formula injection
        if (!s.isEmpty() && "=+-@".indexOf(s.charAt(0)) >= 0 && !s.matches("-?[0-9.]+")) {
            s = "'" + s;
        }
        if (s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r")) {
            return '"' + s.replace("\"", "\"\"") + '"';
        }
        return s;
    }
}
