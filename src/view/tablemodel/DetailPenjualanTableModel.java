package view.tablemodel;

import model.DetailPenjualan;
import util.FormatUtil;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class DetailPenjualanTableModel extends AbstractTableModel {
    private static final String[] COLUMNS = {
            "ID Barang", "Nama Barang", "Jumlah", "Harga Satuan", "Subtotal"
    };

    private List<DetailPenjualan> data = new ArrayList<>();

    public void setData(List<DetailPenjualan> data) {
        this.data = data != null ? new ArrayList<>(data) : new ArrayList<>();
        fireTableDataChanged();
    }

    public List<DetailPenjualan> getData() {
        return data;
    }

    public DetailPenjualan getRow(int rowIndex) {
        return data.get(rowIndex);
    }

    @Override public int getRowCount() { return data.size(); }
    @Override public int getColumnCount() { return COLUMNS.length; }
    @Override public String getColumnName(int col) { return COLUMNS[col]; }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        DetailPenjualan d = data.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> d.getIdBarang();
            case 1 -> d.getNamaBarang() != null ? d.getNamaBarang() : "-";
            case 2 -> d.getJumlah();
            case 3 -> FormatUtil.rupiah(d.getHargaSatuan());
            case 4 -> FormatUtil.rupiah(d.getSubtotal());
            default -> "";
        };
    }
}
