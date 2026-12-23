package view.tablemodel;

import model.LaporanResult;
import util.FormatUtil;

import javax.swing.table.AbstractTableModel;
import java.util.Collections;
import java.util.List;

public class LaporanTableModel extends AbstractTableModel {
    private List<String> columns = Collections.emptyList();
    private List<String> types = Collections.emptyList();
    private List<List<Object>> rows = Collections.emptyList();

    public void setResult(LaporanResult result) {
        if (result == null) {
            this.columns = Collections.emptyList();
            this.types = Collections.emptyList();
            this.rows = Collections.emptyList();
        } else {
            this.columns = result.getColumns() != null ? result.getColumns() : Collections.emptyList();
            this.types = result.getTypes() != null ? result.getTypes() : Collections.emptyList();
            this.rows = result.getRows() != null ? result.getRows() : Collections.emptyList();
        }
        fireTableStructureChanged();
    }

    @Override public int getRowCount() { return rows.size(); }
    @Override public int getColumnCount() { return columns.size(); }
    @Override public String getColumnName(int col) { return columns.get(col); }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        List<Object> row = rows.get(rowIndex);
        Object val = columnIndex < row.size() ? row.get(columnIndex) : null;
        if (val == null) return "-";
        String type = columnIndex < types.size() ? types.get(columnIndex) : "text";
        if ("money".equalsIgnoreCase(type)) return FormatUtil.rupiah(val);
        if ("number".equalsIgnoreCase(type) && val instanceof Number n) return n.longValue();
        return val;
    }
}
