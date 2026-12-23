package view.tablemodel;

import model.Penjualan;
import util.FormatUtil;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class PenjualanTableModel extends AbstractTableModel {
    private static final String[] COLUMNS = {
            "ID Penjualan", "Pelanggan", "Tanggal", "Metode", "Total"
    };

    private List<Penjualan> data = new ArrayList<>();

    public void setData(List<Penjualan> data) {
        this.data = data != null ? new ArrayList<>(data) : new ArrayList<>();
        fireTableDataChanged();
    }

    public Penjualan getRow(int rowIndex) {
        return data.get(rowIndex);
    }

    @Override public int getRowCount() { return data.size(); }
    @Override public int getColumnCount() { return COLUMNS.length; }
    @Override public String getColumnName(int col) { return COLUMNS[col]; }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Penjualan p = data.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> p.getIdPenjualan();
            case 1 -> (p.getIdPelanggan() == null || p.getIdPelanggan().isBlank()) ? "Umum" : p.getIdPelanggan();
            case 2 -> p.getTanggal();
            case 3 -> p.getMetode();
            case 4 -> FormatUtil.rupiah(p.getTotal());
            default -> "";
        };
    }
}
