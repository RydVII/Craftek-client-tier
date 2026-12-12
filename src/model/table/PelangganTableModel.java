package model.table;

import model.Pelanggan;

public class PelangganTableModel extends ListTableModel<Pelanggan> {
    public PelangganTableModel() {
        addColumn("ID", String.class, Pelanggan::getIdPelanggan, 70);
        addColumn("Nama", String.class, Pelanggan::getNama, 180);
        addColumn("No. HP", String.class, Pelanggan::getNoHp, 120);
        addColumn("Alamat", String.class, Pelanggan::getAlamat, 300);
    }
}
