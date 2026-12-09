package dev.galib.arenadesk.ui.components;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javax.swing.table.AbstractTableModel;

/** Read-only table model backed by a list of records and column definitions. */
public class ListTableModel<T> extends AbstractTableModel {

    public record Column<T>(String name, Class<?> type, Function<T, Object> value) {
    }

    private final List<Column<T>> columns;
    private List<T> rows = new ArrayList<>();

    @SafeVarargs
    public ListTableModel(Column<T>... columns) {
        this.columns = List.of(columns);
    }

    public static <T> Column<T> col(String name, Class<?> type, Function<T, Object> value) {
        return new Column<>(name, type, value);
    }

    public void setRows(List<T> rows) {
        this.rows = new ArrayList<>(rows);
        fireTableDataChanged();
    }

    public T row(int modelIndex) {
        return rows.get(modelIndex);
    }

    public List<T> rows() {
        return List.copyOf(rows);
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return columns.size();
    }

    @Override
    public String getColumnName(int c) {
        return columns.get(c).name();
    }

    @Override
    public Class<?> getColumnClass(int c) {
        return columns.get(c).type();
    }

    @Override
    public Object getValueAt(int r, int c) {
        return columns.get(c).value().apply(rows.get(r));
    }
}
