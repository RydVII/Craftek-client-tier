package model.table;

import model.Penjualan;
import util.Lookups;
import util.Money;
import java.time.LocalDate;
import java.util.Map;

public class PenjualanTableModel extends ListTableModel<Penjualan> {

    private Map<String, String> pelanggan = Map.of();

    public PenjualanTableModel() {
        addColumn("ID", String.class, Penjualan::getIdPenjualan, 80);
        addColumn("Tanggal", LocalDate.class, Penjualan::getTanggal, 90);
        addColumn("Pelanggan", String.class,
                p -> p.getIdPelanggan() == null ? "Umum" : Lookups.name(pelanggan, p.getIdPelanggan()), 200);
        addColumn("Metode", String.class, p -> p.getMetode().getLabel(), 90);
        addColumn("Total", Money.class, p -> Money.of(p.getTotal()), 120);
    }

    public void setPelangganNames(Map<String, String> names) {
        this.pelanggan = names;
        fireTableDataChanged();
    }
}
