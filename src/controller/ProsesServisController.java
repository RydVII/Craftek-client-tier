package controller;

import model.gateway.BarangGateway;
import model.gateway.LayananGateway;
import model.gateway.PerangkatGateway;
import model.gateway.ServisGateway;
import model.gateway.TeknisiGateway;
import model.Barang;
import model.DetailServis;
import model.Layanan;
import model.Perangkat;
import model.Servis;
import model.StatusServis;
import model.Teknisi;
import model.table.DetailServisTableModel;
import model.table.ServisTableModel;
import util.AsyncTask;
import util.Lookups;
import util.ValidationException;
import util.Validator;
import view.page.ProsesServisPanel;
import java.util.List;

/** Controller sub-modul Proses Servis: detail layanan / suku cadang dan perubahan status. */
public class ProsesServisController implements Refreshable {

    private record Snapshot(List<Servis> servis, List<Perangkat> perangkat, List<Teknisi> teknisi,
                            List<Layanan> layanan, List<Barang> barang) {
    }

    private record DetailSnapshot(List<DetailServis> rows, long total) {
    }

    private final ProsesServisPanel view;
    private final ServisGateway servisGateway;
    private final PerangkatGateway perangkatGateway;
    private final TeknisiGateway teknisiGateway;
    private final LayananGateway layananGateway;
    private final BarangGateway barangGateway;
    private final ServisTableModel servisModel = new ServisTableModel();
    private final DetailServisTableModel detailModel = new DetailServisTableModel();
    private String currentId;
    private String restoreId;

    public ProsesServisController(ProsesServisPanel view, ServisGateway servisGateway, PerangkatGateway perangkatGateway,
                                  TeknisiGateway teknisiGateway, LayananGateway layananGateway, BarangGateway barangGateway) {
        this.view = view;
        this.servisGateway = servisGateway;
        this.perangkatGateway = perangkatGateway;
        this.teknisiGateway = teknisiGateway;
        this.layananGateway = layananGateway;
        this.barangGateway = barangGateway;
        view.setServisModel(servisModel);
        view.setDetailModel(detailModel);
        bind();
    }

    private void bind() {
        view.addFilterListener(e -> refresh());
        view.addServisSelectionListener(this::onServisSelected);
        view.addTambahDetailListener(e -> tambahDetail());
        view.addHapusDetailListener(e -> hapusDetail());
        view.addMulaiListener(e -> ubahStatus(StatusServis.DIKERJAKAN, null));
        view.addSelesaiListener(e -> ubahStatus(StatusServis.SELESAI,
                "Tandai servis ini selesai?\nDetail layanan tidak dapat diubah lagi setelahnya."));
    }

    public void init() {
        refresh();
    }

    @Override
    public void refresh() {
        final StatusServis filter = view.getFilterStatus();
        AsyncTask.run(view, () -> new Snapshot(servisGateway.findByStatus(filter), perangkatGateway.findAll(),
                teknisiGateway.findAll(), layananGateway.findAll(), barangGateway.findAll()), s -> {
            servisModel.setLookups(Lookups.names(s.perangkat()), Lookups.names(s.teknisi()));
            detailModel.setLookups(Lookups.names(s.layanan()), Lookups.names(s.barang()));
            view.setLayananOptions(s.layanan());
            view.setBarangOptions(s.barang());
            servisModel.setRows(s.servis());
            if (restoreId != null) {
                for (int i = 0; i < s.servis().size(); i++) {
                    if (s.servis().get(i).getIdServis().equals(restoreId)) {
                        view.selectServisRow(i);
                        break;
                    }
                }
                restoreId = null;
            }
        }, this::fail);
    }

    /** Memuat ulang semua data tetapi mempertahankan servis yang sedang dipilih. */
    private void refreshKeepSelection() {
        restoreId = currentId;
        refresh();
    }

    // ------------------------------------------------------------------ pemilihan servis

    private Servis selectedServis() {
        int row = view.getSelectedServisRow();
        return row < 0 ? null : servisModel.getRow(row);
    }

    private void onServisSelected() {
        Servis s = selectedServis();
        if (s == null) {
            currentId = null;
            detailModel.setRows(List.of());
            view.setServisInfo("Pilih servis pada tabel di atas.");
            view.setTotal(0);
            view.setActionState(false, false, false);
            return;
        }
        currentId = s.getIdServis();
        StatusServis st = s.getStatus();
        view.setServisInfo("Servis " + s.getIdServis() + "  -  status: " + st.getLabel() + "  -  keluhan: " + s.getKeluhan());
        view.setActionState(st == StatusServis.MENUNGGU || st == StatusServis.DIKERJAKAN,
                st == StatusServis.MENUNGGU, st == StatusServis.DIKERJAKAN);
        final String id = currentId;
        AsyncTask.run(view, () -> new DetailSnapshot(servisGateway.detailOf(id), servisGateway.totalBiaya(id)), d -> {
            if (id.equals(currentId)) {
                detailModel.setRows(d.rows());
                view.setTotal(d.total());
            }
        }, this::fail);
    }

    // ------------------------------------------------------------------ aksi

    private void tambahDetail() {
        Servis s = selectedServis();
        if (s == null) {
            view.showWarning("Pilih servis terlebih dahulu.");
            return;
        }
        DetailServis detail;
        try {
            Layanan l = Validator.selected("Layanan", view.getLayanan());
            Barang b = view.getBarang();
            detail = new DetailServis(null, s.getIdServis(), l.getIdLayanan(),
                    b == null ? null : b.getIdBarang(), b == null ? 1 : view.getJumlah(), 0);
        } catch (ValidationException ex) {
            view.showWarning(ex.getMessage());
            return;
        }
        AsyncTask.run(view, () -> servisGateway.addDetail(detail), saved -> {
            view.resetDetailForm();
            refreshKeepSelection();
        }, this::fail);
    }

    private void hapusDetail() {
        int row = view.getSelectedDetailRow();
        DetailServis d = row < 0 ? null : detailModel.getRow(row);
        if (d == null) {
            view.showWarning("Pilih detail yang akan dihapus.");
            return;
        }
        if (!view.confirm("Hapus detail " + d.getIdDetail() + " ?")) {
            return;
        }
        AsyncTask.runVoid(view, () -> servisGateway.deleteDetail(d.getIdDetail()), this::refreshKeepSelection, this::fail);
    }

    private void ubahStatus(StatusServis baru, String konfirmasi) {
        Servis s = selectedServis();
        if (s == null) {
            view.showWarning("Pilih servis terlebih dahulu.");
            return;
        }
        if (konfirmasi != null && !view.confirm(konfirmasi)) {
            return;
        }
        AsyncTask.runVoid(view, () -> servisGateway.updateStatus(s.getIdServis(), baru), this::refreshKeepSelection, this::fail);
    }

    private void fail(Exception ex) {
        view.showError(ex.getMessage() == null ? ex.toString() : ex.getMessage());
    }
}
