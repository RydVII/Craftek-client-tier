package controller;

import model.gateway.SupplierGateway;
import model.Supplier;
import model.table.SupplierTableModel;
import util.ValidationException;
import util.Validator;
import view.page.SupplierPanel;

/** Controller sub-modul Supplier. */
public class SupplierController extends CrudController<Supplier, SupplierPanel> {

    public SupplierController(SupplierPanel view, SupplierGateway gateway) {
        super(view, gateway, new SupplierTableModel(), "Supplier");
    }

    @Override
    protected Supplier buildEntity(Supplier selected) throws ValidationException {
        return new Supplier(idOf(selected),
                Validator.text("Nama supplier", view.getNama(), 100, true),
                Validator.phone("No. HP", view.getNoHp(), false),
                Validator.text("Alamat", view.getAlamat(), 255, false));
    }
}
