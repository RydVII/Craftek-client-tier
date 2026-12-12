package model.table;

import model.Supplier;

public class SupplierTableModel extends ListTableModel<Supplier> {
    public SupplierTableModel() {
        addColumn("ID", String.class, Supplier::getIdSupplier, 70);
        addColumn("Nama Supplier", String.class, Supplier::getNamaSupplier, 220);
        addColumn("No. HP", String.class, Supplier::getNoHp, 120);
        addColumn("Alamat", String.class, Supplier::getAlamat, 300);
    }
}
