package controller;

import model.gateway.PerangkatGateway;
import model.gateway.ServisGateway;
import model.gateway.TeknisiGateway;
import model.Perangkat;
import model.Servis;
import model.StatusServis;
import model.Teknisi;
import model.table.ServisTableModel;
import util.Lookups;
import util.ValidationException;
import util.Validator;
import view.page.PendaftaranServisPanel;
import java.util.List;

/** Controller sub-modul Pendaftaran servis. */
public class PendaftaranServisController extends CrudController<Servis, PendaftaranServisPanel> {

    private final PerangkatGateway perangkatGateway;
    private final TeknisiGateway teknisiGateway;
    private final ServisTableModel tableModel;
    private List<Perangkat> perangkat = List.of();
    private List<Teknisi> teknisi = List.of();

    public PendaftaranServisController(PendaftaranServisPanel view, ServisGateway gateway,
                                       PerangkatGateway perangkatGateway, TeknisiGateway teknisiGateway) {
        this(view, gateway, perangkatGateway, teknisiGateway, new ServisTableModel());
    }

    private PendaftaranServisController(PendaftaranServisPanel view, ServisGateway gateway,
                                        PerangkatGateway perangkatGateway, TeknisiGateway teknisiGateway,
                                        ServisTableModel tableModel) {
        super(view, gateway, tableModel, "Servis");
        this.perangkatGateway = perangkatGateway;
        this.teknisiGateway = teknisiGateway;
        this.tableModel = tableModel;
    }

    @Override
    protected void fetchLookups() throws Exception {
        perangkat = perangkatGateway.findAll();
        teknisi = teknisiGateway.findAll();
    }

    @Override
    protected void applyLookups() {
        view.setPerangkatOptions(perangkat);
        view.setTeknisiOptions(teknisi);
        tableModel.setLookups(Lookups.names(perangkat), Lookups.names(teknisi));
    }

    @Override
    protected Servis buildEntity(Servis selected) throws ValidationException {
        Perangkat p = Validator.selected("Perangkat", view.getPerangkat());
        Teknisi t = Validator.selected("Teknisi", view.getTeknisi());
        return new Servis(idOf(selected), p.getIdPerangkat(), t.getIdTeknisi(),
                Validator.date("Tanggal masuk", view.getTanggalMasuk(), true),
                selected == null ? null : selected.getTanggalSelesai(),
                Validator.text("Keluhan", view.getKeluhan(), 255, true),
                selected == null ? StatusServis.MENUNGGU : selected.getStatus());
    }
}
