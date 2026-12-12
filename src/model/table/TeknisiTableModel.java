package model.table;

import model.Teknisi;

public class TeknisiTableModel extends ListTableModel<Teknisi> {
    public TeknisiTableModel() {
        addColumn("ID", String.class, Teknisi::getIdTeknisi, 70);
        addColumn("Nama", String.class, Teknisi::getNama, 200);
        addColumn("No. HP", String.class, Teknisi::getNoHp, 120);
        addColumn("Spesialisasi", String.class, Teknisi::getSpesialisasi, 180);
    }
}
