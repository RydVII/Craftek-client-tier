package model.table;

import model.Barang;
import util.Money;

public class BarangTableModel extends ListTableModel<Barang> {
    public BarangTableModel() {
        addColumn("ID", String.class, Barang::getIdBarang, 70);
        addColumn("Nama Barang", String.class, Barang::getNamaBarang, 260);
        addColumn("Kategori", String.class, b -> b.getKategori().getLabel(), 90);
        addColumn("Harga", Money.class, b -> Money.of(b.getHarga()), 110);
        addColumn("Stok", Integer.class, Barang::getStok, 60);
        addColumn("Stok Min.", Integer.class, Barang::getStokMinimum, 70);
    }

    /** Stok menipis bila jumlah stok sudah mencapai / di bawah stok minimum. */
    public boolean isStokMenipis(int row) {
        Barang b = getRow(row);
        return b != null && b.getStok() <= b.getStokMinimum();
    }
}
