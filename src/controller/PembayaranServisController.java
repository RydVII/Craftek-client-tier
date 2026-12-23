package controller;

import api.PembayaranApiClient;
import api.RealtimeClient;
import model.Pembayaran;
import model.ServisBelumBayar;
import util.FormatUtil;
import view.PembayaranServisPanel;
import worker.pembayaran.DeletePembayaranWorker;
import worker.pembayaran.LoadPembayaranWorker;
import worker.pembayaran.SavePembayaranWorker;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.text.MessageFormat;

public class PembayaranServisController {
    private final PembayaranServisPanel view;
    private final PembayaranApiClient api;
    private int currentTagihan = 0;

    public PembayaranServisController(PembayaranServisPanel view, PembayaranApiClient api, RealtimeClient realtime) {
        this.view = view;
        this.api = api;

        initListeners();
        if (realtime != null) {
            realtime.addListener(msg -> {
                if (msg.contains("pembayaran") || msg.contains("servis")) {
                    SwingUtilities.invokeLater(this::loadData);
                }
            });
        }
        loadData();
    }

    private void initListeners() {
        view.getBtnRefresh().addActionListener(e -> loadData());
        view.getCbServis().addActionListener(e -> loadTagihanTerpilih());
        view.getBtnBayar().addActionListener(e -> prosesBayar());
        view.getBtnBatalkan().addActionListener(e -> batalkanPembayaran());
        view.getBtnCetakNota().addActionListener(e -> cetakNota());
        view.getBtnBatal().addActionListener(e -> {
            view.getTxtUangDiterima().setText("");
            view.getTxtKembalian().setText("Rp 0");
        });

        view.getTxtUangDiterima().getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { hitungKembalian(); }
            @Override public void removeUpdate(DocumentEvent e) { hitungKembalian(); }
            @Override public void changedUpdate(DocumentEvent e) { hitungKembalian(); }
        });
    }

    private void hitungKembalian() {
        String raw = view.getTxtUangDiterima().getText().replaceAll("[^0-9]", "");
        if (raw.isEmpty()) {
            view.getTxtKembalian().setText("Rp 0");
            return;
        }
        try {
            long diterima = Long.parseLong(raw);
            long kembali = Math.max(0, diterima - currentTagihan);
            view.getTxtKembalian().setText(FormatUtil.rupiah(kembali));
        } catch (NumberFormatException ignored) {
            view.getTxtKembalian().setText("Rp 0");
        }
    }

    public void loadData() {
        view.setBusy(true, "Memuat data pembayaran...");
        new LoadPembayaranWorker(api, result -> {
            view.getTableModel().setData(result.pembayaranList());

            JComboBox<ServisBelumBayar> cb = view.getCbServis();
            cb.removeAllItems();
            if (result.belumBayarList() != null) {
                for (ServisBelumBayar s : result.belumBayarList()) {
                    cb.addItem(s);
                }
            }
            view.setBusy(false, "Total pembayaran: " + view.getTableModel().getRowCount());
            loadTagihanTerpilih();
        }, ex -> {
            view.setBusy(false, "Gagal memuat data");
            JOptionPane.showMessageDialog(view, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }).execute();
    }

    private void loadTagihanTerpilih() {
        ServisBelumBayar selected = (ServisBelumBayar) view.getCbServis().getSelectedItem();
        if (selected == null) {
            currentTagihan = 0;
            view.getLblTotal().setText("Total: Rp 0");
            hitungKembalian();
            return;
        }
        view.getLblTotal().setText("Total: Menghitung...");
        new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() throws Exception {
                return api.getTagihan(selected.getIdServis());
            }

            @Override
            protected void done() {
                try {
                    currentTagihan = get();
                    view.getLblTotal().setText("Total: " + FormatUtil.rupiah(currentTagihan));
                } catch (Exception ex) {
                    currentTagihan = 0;
                    view.getLblTotal().setText("Total: Rp 0");
                }
                hitungKembalian();
            }
        }.execute();
    }

    private void prosesBayar() {
        ServisBelumBayar selected = (ServisBelumBayar) view.getCbServis().getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(view, "Tidak ada servis yang siap dibayar.", "Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String metode = view.getSelectedMetode();
        view.setBusy(true, "Memproses pembayaran...");
        new SavePembayaranWorker(api, selected.getIdServis(), metode, created -> {
            view.getTxtUangDiterima().setText("");
            view.getTxtKembalian().setText("Rp 0");
            JOptionPane.showMessageDialog(view,
                    "Pembayaran berhasil: " + created.getIdPembayaran() + " (" + FormatUtil.rupiah(created.getTotal()) + ")",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadData();
        }, ex -> {
            view.setBusy(false, "Gagal memproses pembayaran");
            JOptionPane.showMessageDialog(view, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }).execute();
    }

    private void cetakNota() {
        try {
            view.getTable().print(JTable.PrintMode.FIT_WIDTH,
                    new MessageFormat("Craftek Computer - Nota Pembayaran Servis"),
                    new MessageFormat("Halaman {0}"));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(view, "Gagal mencetak nota: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void batalkanPembayaran() {
        int viewRow = view.getTable().getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(view, "Pilih baris pembayaran yang ingin dibatalkan.", "Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = view.getTable().convertRowIndexToModel(viewRow);
        Pembayaran p = view.getTableModel().getRow(modelRow);

        int confirm = JOptionPane.showConfirmDialog(view,
                "Batalkan pembayaran " + p.getIdPembayaran() + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        view.setBusy(true, "Membatalkan pembayaran...");
        new DeletePembayaranWorker(api, p.getIdPembayaran(), () -> {
            JOptionPane.showMessageDialog(view, "Pembayaran dibatalkan.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadData();
        }, ex -> {
            view.setBusy(false, "Gagal membatalkan");
            JOptionPane.showMessageDialog(view, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }).execute();
    }
}
