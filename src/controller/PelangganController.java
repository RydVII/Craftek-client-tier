package controller;

import model.gateway.PelangganGateway;
import model.Pelanggan;
import model.table.PelangganTableModel;
import util.ValidationException;
import util.Validator;
import view.page.PelangganPanel;

/** Controller sub-modul Pelanggan. */
public class PelangganController extends CrudController<Pelanggan, PelangganPanel> {

    public PelangganController(PelangganPanel view, PelangganGateway gateway) {
        super(view, gateway, new PelangganTableModel(), "Pelanggan");
    }

    @Override
    protected Pelanggan buildEntity(Pelanggan selected) throws ValidationException {
        return new Pelanggan(idOf(selected),
                Validator.text("Nama", view.getNama(), 100, true),
                Validator.phone("No. HP", view.getNoHp(), false),
                Validator.text("Alamat", view.getAlamat(), 255, false));
    }
}
