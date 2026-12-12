package model.table;

import model.StokMasuk;
import util.Lookups;
import util.Money;
import java.time.LocalDate;
import java.util.Map;

public class StokMasukTableModel extends ListTableModel<StokMasuk> {

    private Map<String, String> supplier = Map.of();
    private Map<String, String> barang = Map.of();

    public StokMasukTableModel() {
        addColumn("ID", String.class, StokMasuk::getIdStokMasuk, 70);
        addColumn("Tanggal", LocalDate.class, StokMasuk::getTanggal, 90);
        addColumn("Supplier", String.class, s -> Lookups.name(supplier, s.getIdSupplier()), 200);
        addColumn("Barang", String.class, s -> Lookups.name(barang, s.getIdBarang()), 220);
        addColumn("Jumlah", Integer.class, StokMasuk::getJumlah, 60);
        addColumn("Harga Beli", Money.class, s -> Money.of(s.getHargaBeli()), 100);
        addColumn("Total", Money.class, s -> Money.of((long) s.getJumlah() * s.getHargaBeli()), 110);
    }

    public void setLookups(Map<String, String> supplier, Map<String, String> barang) {
        this.supplier = supplier;
        this.barang = barang;
        fireTableDataChanged();
    }
}
