package controller;

import api.PenjualanApiClient;
import api.RealtimeClient;
import model.BarangOption;
import model.DetailPenjualan;
import model.PelangganOption;
import model.Penjualan;
import util.FormatUtil;
import view.PenjualanPanel;
import view.tablemodel.DetailPenjualanTableModel;
import worker.penjualan.DeletePenjualanWorker;
import worker.penjualan.LoadPenjualanWorker;
import worker.penjualan.SavePenjualanWorker;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class PenjualanController {
    private final PenjualanPanel view;
    private final PenjualanApiClient api;
    private final List<DetailPenjualan> keranjang = new ArrayList<>();

    public PenjualanController(PenjualanPanel view, PenjualanApiClient api, RealtimeClient realtime) {
        this.view = view;
        this.api = api;

        initListeners();
        if (realtime != null) {
            realtime.addListener(msg -> {
                if (msg.contains("penjualan") || msg.contains("barang")) {
                    SwingUtilities.invokeLater(this::loadData);
                }
            });
        }
        loadData();
    }

    private void initListeners() {
        view.getBtnRefresh().addActionListener(e -> loadData());
        view.getBtnTambahItem().addActionListener(e -> tambahItemKeKeranjang());
        view.getBtnHapusItem().addActionListener(e -> hapusItemDariKeranjang());
        view.getBtnSimpan().addActionListener(e -> simpanPenjualan());
        view.getBtnLihatDetail().addActionListener(e -> lihatDetailPenjualan());
        view.getBtnBatalkan().addActionListener(e -> batalkanPenjualan());
    }

    public void loadData() {
        view.setBusy(true, "Memuat data penjualan...");
        new LoadPenjualanWorker(api, result -> {
            view.getPenjualanModel().setData(result.penjualanList());

            JComboBox<BarangOption> cbBarang = view.getCbBarang();
            cbBarang.removeAllItems();
            if (result.barangList() != null) {
                for (BarangOption b : result.barangList()) {
                    cbBarang.addItem(b);
                }
            }

            JComboBox<PelangganOption> cbPelanggan = view.getCbPelanggan();
            cbPelanggan.removeAllItems();
            cbPelanggan.addItem(new PelangganOption(null, "Pembeli Umum"));
            if (result.pelangganList() != null) {
                for (PelangganOption p : result.pelangganList()) {
                    cbPelanggan.addItem(p);
                }
            }

            view.setBusy(false, "Total transaksi penjualan: " + view.getPenjualanModel().getRowCount());
        }, ex -> {
            view.setBusy(false, "Gagal memuat data");
            JOptionPane.showMessageDialog(view, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }).execute();
    }

    private void tambahItemKeKeranjang() {
        BarangOption barang = (BarangOption) view.getCbBarang().getSelectedItem();
        if (barang == null) return;

        int jumlah = (Integer) view.getSpJumlah().getValue();
        if (jumlah > barang.getStok()) {
            JOptionPane.showMessageDialog(view,
                    "Stok " + barang.getNamaBarang() + " hanya tersisa " + barang.getStok(),
                    "Stok Tidak Cukup", JOptionPane.WARNING_MESSAGE);
            return;
        }

        for (DetailPenjualan item : keranjang) {
            if (item.getIdBarang().equals(barang.getIdBarang())) {
                item.setJumlah(item.getJumlah() + jumlah);
                refreshKeranjang();
                return;
            }
        }
        keranjang.add(new DetailPenjualan(barang.getIdBarang(), barang.getNamaBarang(), jumlah, barang.getHarga()));
        refreshKeranjang();
    }

    private void hapusItemDariKeranjang() {
        int row = view.getTblKeranjang().getSelectedRow();
        if (row < 0) return;
        keranjang.remove(row);
        refreshKeranjang();
    }

    private void refreshKeranjang() {
        view.getKeranjangModel().setData(keranjang);
        long total = 0;
        for (DetailPenjualan d : keranjang) {
            total += d.getSubtotal();
        }
        view.getLblTotalKeranjang().setText("Total: " + FormatUtil.rupiah(total));
    }

    private void simpanPenjualan() {
        if (keranjang.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Keranjang masih kosong.", "Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        PelangganOption pel = (PelangganOption) view.getCbPelanggan().getSelectedItem();
        String idPelanggan = pel != null ? pel.getIdPelanggan() : null;
        String metode = (String) view.getCbMetode().getSelectedItem();

        view.setBusy(true, "Menyimpan penjualan...");
        new SavePenjualanWorker(api, idPelanggan, metode, new ArrayList<>(keranjang), created -> {
            keranjang.clear();
            refreshKeranjang();
            JOptionPane.showMessageDialog(view,
                    "Penjualan tersimpan: " + created.getIdPenjualan() + " (" + FormatUtil.rupiah(created.getTotal()) + ")",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadData();
        }, ex -> {
            view.setBusy(false, "Gagal menyimpan penjualan");
            JOptionPane.showMessageDialog(view, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }).execute();
    }

    private void lihatDetailPenjualan() {
        int viewRow = view.getTblPenjualan().getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(view, "Pilih transaksi penjualan terlebih dahulu.", "Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = view.getTblPenjualan().convertRowIndexToModel(viewRow);
        Penjualan p = view.getPenjualanModel().getRow(modelRow);

        view.setBusy(true, "Memuat detail " + p.getIdPenjualan() + "...");
        new SwingWorker<List<DetailPenjualan>, Void>() {
            @Override
            protected List<DetailPenjualan> doInBackground() throws Exception {
                return api.findDetail(p.getIdPenjualan());
            }

            @Override
            protected void done() {
                view.setBusy(false, "Siap");
                try {
                    DetailPenjualanTableModel model = new DetailPenjualanTableModel();
                    model.setData(get());
                    JTable tbl = new JTable(model);
                    JScrollPane sp = new JScrollPane(tbl);
                    sp.setPreferredSize(new java.awt.Dimension(560, 240));
                    JOptionPane.showMessageDialog(view, sp, "Detail Penjualan " + p.getIdPenjualan(), JOptionPane.PLAIN_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(view, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void batalkanPenjualan() {
        int viewRow = view.getTblPenjualan().getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(view, "Pilih transaksi penjualan yang ingin dibatalkan.", "Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = view.getTblPenjualan().convertRowIndexToModel(viewRow);
        Penjualan p = view.getPenjualanModel().getRow(modelRow);

        int confirm = JOptionPane.showConfirmDialog(view,
                "Batalkan penjualan " + p.getIdPenjualan() + "? Stok barang akan dikembalikan.",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        view.setBusy(true, "Membatalkan penjualan...");
        new DeletePenjualanWorker(api, p.getIdPenjualan(), () -> {
            JOptionPane.showMessageDialog(view, "Penjualan dibatalkan.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadData();
        }, ex -> {
            view.setBusy(false, "Gagal membatalkan");
            JOptionPane.showMessageDialog(view, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }).execute();
    }
}
