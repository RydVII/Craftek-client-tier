package view.tablemodel;

import model.Pembayaran;
import util.FormatUtil;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class PembayaranTableModel extends AbstractTableModel {
    private static final String[] COLUMNS = {
            "ID Pembayaran", "ID Servis", "Tanggal Bayar", "Metode", "Total"
    };

    private List<Pembayaran> data = new ArrayList<>();

    public void setData(List<Pembayaran> data) {
        this.data = data != null ? new ArrayList<>(data) : new ArrayList<>();
        fireTableDataChanged();
    }

    public Pembayaran getRow(int rowIndex) {
        return data.get(rowIndex);
    }

    @Override public int getRowCount() { return data.size(); }
    @Override public int getColumnCount() { return COLUMNS.length; }
    @Override public String getColumnName(int col) { return COLUMNS[col]; }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Pembayaran p = data.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> p.getIdPembayaran();
            case 1 -> p.getIdServis();
            case 2 -> p.getTanggalBayar();
            case 3 -> p.getMetode();
            case 4 -> FormatUtil.rupiah(p.getTotal());
            default -> "";
        };
    }
}
