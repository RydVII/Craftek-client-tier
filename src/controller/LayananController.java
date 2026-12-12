package controller;

import model.gateway.LayananGateway;
import model.Layanan;
import model.table.LayananTableModel;
import util.ValidationException;
import util.Validator;
import view.page.LayananPanel;

/** Controller menu Layanan (Daftar Layanan). */
public class LayananController extends CrudController<Layanan, LayananPanel> {

    public LayananController(LayananPanel view, LayananGateway gateway) {
        super(view, gateway, new LayananTableModel(), "Layanan");
    }

    @Override
    protected Layanan buildEntity(Layanan selected) throws ValidationException {
        return new Layanan(idOf(selected),
                Validator.text("Nama layanan", view.getNama(), 100, true),
                Validator.text("Kategori", view.getKategori(), 50, false),
                Validator.integer("Biaya jasa", view.getBiaya(), 0),
                Validator.integer("Garansi", view.getGaransi(), 0));
    }
}
