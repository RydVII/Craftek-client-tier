package controller;

import model.gateway.BarangGateway;
import model.gateway.PelangganGateway;
import model.gateway.PenjualanGateway;
import model.Barang;
import model.DetailPenjualan;
import model.Pelanggan;
import model.Penjualan;
import model.table.KeranjangTableModel;
import model.table.PenjualanTableModel;
import util.AsyncTask;
import util.Format;
import util.Lookups;
import util.ValidationException;
import util.Validator;
import view.page.PenjualanBarangPanel;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Controller sub-modul Penjualan Barang (keranjang di client, disimpan sekaligus ke server). */
public class PenjualanController implements Refreshable {

    private record Snapshot(List<Pelanggan> pelanggan, List<Barang> barang, List<Penjualan> riwayat) {
    }

    private final PenjualanBarangPanel view;
    private final PenjualanGateway gateway;
    private final PelangganGateway pelangganGateway;
    private final BarangGateway barangGateway;
    private final KeranjangTableModel keranjangModel = new KeranjangTableModel();
    private final PenjualanTableModel riwayatModel = new PenjualanTableModel();
    private final List<DetailPenjualan> keranjang = new ArrayList<>();
    private List<Barang> barang = List.of();

    public PenjualanController(PenjualanBarangPanel view, PenjualanGateway gateway, PelangganGateway pelangganGateway,
                               BarangGateway barangGateway) {
        this.view = view;
        this.gateway = gateway;
        this.pelangganGateway = pelangganGateway;
        this.barangGateway = barangGateway;
        view.setKeranjangModel(keranjangModel);
        view.setRiwayatModel(riwayatModel);
        view.addRefreshListener(e -> refresh());
        view.addTambahListener(e -> tambahKeKeranjang());
        view.addHapusItemListener(e -> hapusItem());
        view.addKosongkanListener(e -> kosongkan());
        view.addSimpanListener(e -> simpan());
        view.addBatalkanListener(e -> batalkan());
    }

    public void init() {
        refresh();
    }

    @Override
    public void refresh() {
        AsyncTask.run(view, () -> new Snapshot(pelangganGateway.findAll(), barangGateway.findAll(), gateway.findAll()), s -> {
            barang = s.barang();
            view.setPelangganOptions(s.pelanggan());
            view.setBarangOptions(s.barang());
            keranjangModel.setBarangNames(Lookups.names(s.barang()));
            riwayatModel.setPelangganNames(Lookups.names(s.pelanggan()));
            riwayatModel.setRows(s.riwayat());
        }, this::fail);
    }

    // ------------------------------------------------------------------ keranjang

    private void tambahKeKeranjang() {
        try {
            Barang b = Validator.selected("Barang", view.getBarang());
            int jumlah = view.getJumlah();
            DetailPenjualan ada = cari(b.getIdBarang());
            int sudah = ada == null ? 0 : ada.getJumlah();
            if (sudah + jumlah > b.getStok()) {
                throw new ValidationException("Stok " + b.getNamaBarang() + " tidak cukup (tersisa " + b.getStok()
                        + ", di keranjang " + sudah + ").");
            }
            if (ada != null) {
                ada.setJumlah(sudah + jumlah);
            } else {
                keranjang.add(new DetailPenjualan(null, null, b.getIdBarang(), jumlah, b.getHarga(), 0));
            }
            perbaruiKeranjang();
        } catch (ValidationException ex) {
            view.showWarning(ex.getMessage());
        }
    }

    private DetailPenjualan cari(String idBarang) {
        for (DetailPenjualan d : keranjang) {
            if (d.getIdBarang().equals(idBarang)) {
                return d;
            }
        }
        return null;
    }

    private void hapusItem() {
        int row = view.getSelectedItemRow();
        if (row >= 0 && row < keranjang.size()) {
            keranjang.remove(row);
            perbaruiKeranjang();
        }
    }

    private void kosongkan() {
        if (keranjang.isEmpty() || view.confirm("Kosongkan keranjang?")) {
            keranjang.clear();
            perbaruiKeranjang();
        }
    }

    private void perbaruiKeranjang() {
        keranjangModel.setRows(keranjang);
        view.showTotal(keranjangModel.total(), !keranjang.isEmpty());
    }

    // ------------------------------------------------------------------ simpan / batal

    private void simpan() {
        if (keranjang.isEmpty()) {
            view.showWarning("Keranjang masih kosong.");
            return;
        }
        Pelanggan pl = view.getPelanggan();
        Penjualan p = new Penjualan(null, pl == null ? null : pl.getIdPelanggan(), LocalDate.now(), 0, view.getMetode());
        List<DetailPenjualan> items = new ArrayList<>(keranjang);
        AsyncTask.run(view, () -> gateway.simpan(p, items), hasil -> {
            view.showInfo("Penjualan " + hasil.getIdPenjualan() + " tersimpan.\nTotal: " + Format.rupiah(hasil.getTotal()));
            keranjang.clear();
            perbaruiKeranjang();
            view.resetInput();
            refresh();
        }, this::fail);
    }

    private void batalkan() {
        int row = view.getSelectedRiwayatRow();
        Penjualan p = row < 0 ? null : riwayatModel.getRow(row);
        if (p == null) {
            view.showWarning("Pilih penjualan yang akan dibatalkan.");
            return;
        }
        if (!view.confirm("Batalkan penjualan " + p.getIdPenjualan() + "?\nStok barang akan dikembalikan.")) {
            return;
        }
        AsyncTask.runVoid(view, () -> gateway.batalkan(p.getIdPenjualan()), this::refresh, this::fail);
    }

    private void fail(Exception ex) {
        view.showError(ex.getMessage() == null ? ex.toString() : ex.getMessage());
    }
}
