package model.table;

import model.Servis;
import util.Lookups;
import java.time.LocalDate;
import java.util.Map;

public class ServisTableModel extends ListTableModel<Servis> {

    private Map<String, String> perangkat = Map.of();
    private Map<String, String> teknisi = Map.of();

    public ServisTableModel() {
        addColumn("ID", String.class, Servis::getIdServis, 70);
        addColumn("Tgl Masuk", LocalDate.class, Servis::getTanggalMasuk, 90);
        addColumn("Tgl Selesai", LocalDate.class, Servis::getTanggalSelesai, 90);
        addColumn("Perangkat", String.class, s -> Lookups.name(perangkat, s.getIdPerangkat()), 200);
        addColumn("Teknisi", String.class, s -> Lookups.name(teknisi, s.getIdTeknisi()), 150);
        addColumn("Keluhan", String.class, Servis::getKeluhan, 260);
        addColumn("Status", String.class, s -> s.getStatus().getLabel(), 90);
    }

    public void setLookups(Map<String, String> perangkat, Map<String, String> teknisi) {
        this.perangkat = perangkat;
        this.teknisi = teknisi;
        fireTableDataChanged();
    }
}
