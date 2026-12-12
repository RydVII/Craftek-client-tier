package controller;

import model.gateway.PembayaranGateway;
import model.gateway.PerangkatGateway;
import model.gateway.TeknisiGateway;
import model.Pembayaran;
import model.Perangkat;
import model.Servis;
import model.Teknisi;
import model.table.PembayaranTableModel;
import model.table.ServisTableModel;
import util.AsyncTask;
import util.Format;
import util.Lookups;
import view.page.PembayaranServisPanel;
import java.util.List;

/** Controller sub-modul Pembayaran Servis. */
public class PembayaranController implements Refreshable {

    private record Snapshot(List<Servis> servis, List<Pembayaran> riwayat, List<Perangkat> perangkat, List<Teknisi> teknisi) {
    }

    private final PembayaranServisPanel view;
    private final PembayaranGateway gateway;
    private final PerangkatGateway perangkatGateway;
    private final TeknisiGateway teknisiGateway;
    private final ServisTableModel servisModel = new ServisTableModel();
    private final PembayaranTableModel riwayatModel = new PembayaranTableModel();
    private long currentTotal;

    public PembayaranController(PembayaranServisPanel view, PembayaranGateway gateway,
                                PerangkatGateway perangkatGateway, TeknisiGateway teknisiGateway) {
        this.view = view;
        this.gateway = gateway;
        this.perangkatGateway = perangkatGateway;
        this.teknisiGateway = teknisiGateway;
        view.setServisModel(servisModel);
        view.setRiwayatModel(riwayatModel);
        view.addRefreshListener(e -> refresh());
        view.addServisSelectionListener(this::onServisSelected);
        view.addBayarListener(e -> bayar());
        view.addBatalkanListener(e -> batalkan());
    }

    public void init() {
        refresh();
    }

    @Override
    public void refresh() {
        AsyncTask.run(view, () -> new Snapshot(gateway.findServisBelumBayar(), gateway.findAll(),
                perangkatGateway.findAll(), teknisiGateway.findAll()), s -> {
            servisModel.setLookups(Lookups.names(s.perangkat()), Lookups.names(s.teknisi()));
            servisModel.setRows(s.servis());
            riwayatModel.setRows(s.riwayat());
            view.showTagihan(null, 0);
        }, this::fail);
    }

    private Servis selectedServis() {
        int row = view.getSelectedServisRow();
        return row < 0 ? null : servisModel.getRow(row);
    }

    private void onServisSelected() {
        Servis s = selectedServis();
        if (s == null) {
            currentTotal = 0;
            view.showTagihan(null, 0);
            return;
        }
        final String id = s.getIdServis();
        AsyncTask.run(view, () -> gateway.totalTagihan(id), total -> {
            Servis now = selectedServis();
            if (now != null && now.getIdServis().equals(id)) {
                currentTotal = total;
                view.showTagihan(id, total);
            }
        }, this::fail);
    }

    private void bayar() {
        Servis s = selectedServis();
        if (s == null) {
            view.showWarning("Pilih servis yang akan dibayar.");
            return;
        }
        var metode = view.getMetode();
        if (!view.confirm("Proses pembayaran servis " + s.getIdServis() + " sebesar " + Format.rupiah(currentTotal)
                + " (" + metode.getLabel() + ")?")) {
            return;
        }
        AsyncTask.run(view, () -> gateway.bayar(s.getIdServis(), metode), p -> {
            view.showInfo("Pembayaran " + p.getIdPembayaran() + " berhasil.\nTotal: " + Format.rupiah(p.getTotal())
                    + "\nStatus servis kini: Diambil.");
            refresh();
        }, this::fail);
    }

    private void batalkan() {
        int row = view.getSelectedRiwayatRow();
        Pembayaran p = row < 0 ? null : riwayatModel.getRow(row);
        if (p == null) {
            view.showWarning("Pilih pembayaran yang akan dibatalkan.");
            return;
        }
        if (!view.confirm("Batalkan pembayaran " + p.getIdPembayaran() + "?\nStatus servis kembali menjadi Selesai.")) {
            return;
        }
        AsyncTask.runVoid(view, () -> gateway.batalkan(p.getIdPembayaran()), this::refresh, this::fail);
    }

    private void fail(Exception ex) {
        view.showError(ex.getMessage() == null ? ex.toString() : ex.getMessage());
    }
}
