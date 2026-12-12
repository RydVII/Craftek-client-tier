package controller;

import model.gateway.TeknisiGateway;
import model.Teknisi;
import model.table.TeknisiTableModel;
import util.ValidationException;
import util.Validator;
import view.page.TeknisiPanel;

/** Controller sub-modul Teknisi. */
public class TeknisiController extends CrudController<Teknisi, TeknisiPanel> {

    public TeknisiController(TeknisiPanel view, TeknisiGateway gateway) {
        super(view, gateway, new TeknisiTableModel(), "Teknisi");
    }

    @Override
    protected Teknisi buildEntity(Teknisi selected) throws ValidationException {
        return new Teknisi(idOf(selected),
                Validator.text("Nama", view.getNama(), 100, true),
                Validator.phone("No. HP", view.getNoHp(), false),
                Validator.text("Spesialisasi", view.getSpesialisasi(), 50, false));
    }
}
