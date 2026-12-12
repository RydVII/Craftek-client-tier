package model.table;

import model.DetailPenjualan;
import util.Lookups;
import util.Money;
import java.util.Map;

/** Isi keranjang pada transaksi penjualan barang (belum disimpan ke server). */
public class KeranjangTableModel extends ListTableModel<DetailPenjualan> {

    private Map<String, String> barang = Map.of();

    public KeranjangTableModel() {
        addColumn("Barang", String.class, d -> Lookups.name(barang, d.getIdBarang()), 280);
        addColumn("Harga", Money.class, d -> Money.of(d.getHargaSatuan()), 110);
        addColumn("Jumlah", Integer.class, DetailPenjualan::getJumlah, 60);
        addColumn("Subtotal", Money.class, d -> Money.of((long) d.getJumlah() * d.getHargaSatuan()), 120);
    }

    public void setBarangNames(Map<String, String> names) {
        this.barang = names;
        fireTableDataChanged();
    }

    public long total() {
        long sum = 0;
        for (DetailPenjualan d : getRows()) {
            sum += (long) d.getJumlah() * d.getHargaSatuan();
        }
        return sum;
    }
}
