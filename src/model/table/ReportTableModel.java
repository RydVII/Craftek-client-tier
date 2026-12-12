package model.table;

import model.ReportTable;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/** TableModel untuk menampilkan {@link ReportTable} pada modul Laporan Riwayat. */
public class ReportTableModel extends AbstractTableModel {

    private String[] columns = new String[0];
    private List<Object[]> rows = new ArrayList<>();

    public void setReport(ReportTable report) {
        this.columns = report.getColumns();
        this.rows = report.getRows();
        fireTableStructureChanged();
    }

    public void clear() {
        this.columns = new String[0];
        this.rows = new ArrayList<>();
        fireTableStructureChanged();
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Class<?> getColumnClass(int column) {
        for (Object[] row : rows) {
            if (row[column] != null) {
                return row[column].getClass();
            }
        }
        return Object.class;
    }

    @Override
    public Object getValueAt(int row, int column) {
        return rows.get(row)[column];
    }
}
