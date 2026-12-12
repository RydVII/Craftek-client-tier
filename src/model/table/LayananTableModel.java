package model.table;

import model.Layanan;
import util.Money;

public class LayananTableModel extends ListTableModel<Layanan> {
    public LayananTableModel() {
        addColumn("ID", String.class, Layanan::getIdLayanan, 70);
        addColumn("Nama Layanan", String.class, Layanan::getNamaLayanan, 260);
        addColumn("Kategori", String.class, Layanan::getKategori, 110);
        addColumn("Biaya Jasa", Money.class, l -> Money.of(l.getBiayaJasa()), 110);
        addColumn("Garansi (hari)", Integer.class, Layanan::getGaransiHari, 100);
    }
}
