package controller;

import model.gateway.PelangganGateway;
import model.gateway.PerangkatGateway;
import model.Pelanggan;
import model.Perangkat;
import model.table.PerangkatTableModel;
import util.Lookups;
import util.ValidationException;
import util.Validator;
import view.page.PerangkatPanel;
import java.time.LocalDate;
import java.util.List;

/** Controller sub-modul Perangkat (memuat daftar pelanggan untuk combo box). */
public class PerangkatController extends CrudController<Perangkat, PerangkatPanel> {

    private final PelangganGateway pelangganGateway;
    private final PerangkatTableModel tableModel;
    private List<Pelanggan> pelanggan = List.of();

    public PerangkatController(PerangkatPanel view, PerangkatGateway gateway, PelangganGateway pelangganGateway) {
        this(view, gateway, pelangganGateway, new PerangkatTableModel());
    }

    private PerangkatController(PerangkatPanel view, PerangkatGateway gateway, PelangganGateway pelangganGateway,
                                PerangkatTableModel tableModel) {
        super(view, gateway, tableModel, "Perangkat");
        this.pelangganGateway = pelangganGateway;
        this.tableModel = tableModel;
    }

    @Override
    protected void fetchLookups() throws Exception {
        pelanggan = pelangganGateway.findAll();
    }

    @Override
    protected void applyLookups() {
        view.setPelangganOptions(pelanggan);
        tableModel.setPelangganNames(Lookups.names(pelanggan));
    }

    @Override
    protected Perangkat buildEntity(Perangkat selected) throws ValidationException {
        Pelanggan pemilik = Validator.selected("Pelanggan", view.getPelanggan());
        return new Perangkat(idOf(selected), pemilik.getIdPelanggan(),
                Validator.text("Merk", view.getMerk(), 50, true),
                Validator.text("Tipe", view.getTipe(), 50, true),
                Validator.text("Serial number", view.getSerial(), 50, true),
                Validator.optionalInteger("Tahun", view.getTahun(), 1990, LocalDate.now().getYear() + 1));
    }
}
