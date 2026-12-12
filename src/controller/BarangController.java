package controller;

import model.gateway.BarangGateway;
import model.Barang;
import model.table.BarangTableModel;
import util.ValidationException;
import util.Validator;
import view.page.BarangPanel;

/** Controller sub-modul Barang. */
public class BarangController extends CrudController<Barang, BarangPanel> {

    public BarangController(BarangPanel view, BarangGateway gateway) {
        super(view, gateway, new BarangTableModel(), "Barang");
    }

    @Override
    protected Barang buildEntity(Barang selected) throws ValidationException {
        return new Barang(idOf(selected),
                Validator.text("Nama barang", view.getNama(), 100, true),
                Validator.selected("Kategori", view.getKategori()),
                Validator.integer("Harga", view.getHarga(), 0),
                Validator.integer("Stok", view.getStok(), 0),
                Validator.integer("Stok minimum", view.getStokMinimum(), 0));
    }
}
