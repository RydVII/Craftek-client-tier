package model.table;

import model.DetailServis;
import util.Lookups;
import util.Money;
import java.util.Map;

public class DetailServisTableModel extends ListTableModel<DetailServis> {

    private Map<String, String> layanan = Map.of();
    private Map<String, String> barang = Map.of();

    public DetailServisTableModel() {
        addColumn("ID", String.class, DetailServis::getIdDetail, 70);
        addColumn("Layanan", String.class, d -> Lookups.name(layanan, d.getIdLayanan()), 230);
        addColumn("Suku Cadang / Barang", String.class, d -> Lookups.name(barang, d.getIdBarang()), 230);
        addColumn("Jumlah", Integer.class, DetailServis::getJumlah, 60);
        addColumn("Subtotal", Money.class, d -> Money.of(d.getSubtotal()), 110);
    }

    public void setLookups(Map<String, String> layanan, Map<String, String> barang) {
        this.layanan = layanan;
        this.barang = barang;
        fireTableDataChanged();
    }
}
