package model.table;

import model.Perangkat;
import util.Lookups;
import java.util.Map;

public class PerangkatTableModel extends ListTableModel<Perangkat> {

    private Map<String, String> pelanggan = Map.of();

    public PerangkatTableModel() {
        addColumn("ID", String.class, Perangkat::getIdPerangkat, 70);
        addColumn("Pelanggan", String.class, p -> Lookups.name(pelanggan, p.getIdPelanggan()), 180);
        addColumn("Merk", String.class, Perangkat::getMerk, 90);
        addColumn("Tipe", String.class, Perangkat::getTipe, 150);
        addColumn("Serial Number", String.class, Perangkat::getSerialNumber, 130);
        addColumn("Tahun", Integer.class, Perangkat::getTahun, 60);
    }

    public void setPelangganNames(Map<String, String> names) {
        this.pelanggan = names;
        fireTableDataChanged();
    }
}
