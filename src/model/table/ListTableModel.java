package model.table;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javax.swing.table.AbstractTableModel;

/**
 * TableModel generik berbasis daftar entity. Subclass cukup mendaftarkan kolom
 * lewat {@link #addColumn(String, Class, Function, int)}.
 */
public class ListTableModel<T> extends AbstractTableModel {

    private record Column<T>(String name, Class<?> type, Function<T, Object> getter, int width) {
    }

    private final List<Column<T>> columns = new ArrayList<>();
    private List<T> rows = new ArrayList<>();

    protected void addColumn(String name, Class<?> type, Function<T, Object> getter, int width) {
        columns.add(new Column<>(name, type, getter, width));
    }

    public void setRows(List<T> data) {
        rows = new ArrayList<>(data);
        fireTableDataChanged();
    }

    public T getRow(int index) {
        return index >= 0 && index < rows.size() ? rows.get(index) : null;
    }

    public List<T> getRows() {
        return new ArrayList<>(rows);
    }

    /** Lebar relatif kolom, dipakai untuk mengatur lebar awal kolom JTable. */
    public int getColumnWidth(int column) {
        return columns.get(column).width();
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
    public String getColumnName(int column) {
        return columns.get(column).name();
    }

    @Override
    public Class<?> getColumnClass(int column) {
        return columns.get(column).type();
    }

    @Override
    public Object getValueAt(int row, int column) {
        return columns.get(column).getter().apply(rows.get(row));
    }
}
