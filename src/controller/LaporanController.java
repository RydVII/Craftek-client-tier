package controller;

import api.LaporanApiClient;
import model.LaporanResult;
import util.ReportExporter;
import view.LaporanPanel;
import worker.laporan.LoadLaporanWorker;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
import java.io.File;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public class LaporanController {
    private final LaporanPanel view;
    private final LaporanApiClient api;
    private LaporanResult lastResult;
    private String lastJenis;
    private String lastPeriode;

    public LaporanController(LaporanPanel view, LaporanApiClient api) {
        this.view = view;
        this.api = api;

        for (Map.Entry<String, JButton> entry : view.getTabButtons().entrySet()) {
            entry.getValue().addActionListener(e -> {
                view.setActiveJenis(entry.getKey());
                loadLaporan();
            });
        }

        view.getBtnTampilkan().addActionListener(e -> loadLaporan());
        view.getBtnExportCsv().addActionListener(e -> exportCsv());
        view.getBtnCetak().addActionListener(e -> cetakLaporan());
        view.getCbStatus().addActionListener(e -> applyTableFilter());
        view.getTxtCari().getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyTableFilter(); }
            @Override public void removeUpdate(DocumentEvent e) { applyTableFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { applyTableFilter(); }
        });
    }

    public void loadLaporan() {
        String jenis = view.getActiveJenis();
        String dari = view.getTxtDari().getText().trim();
        String sampai = view.getTxtSampai().getText().trim();

        if (dari.isEmpty() || sampai.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Tanggal Dari dan Sampai wajib diisi (YYYY-MM-DD).",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        view.setBusy(true, "Memuat laporan " + jenis + " di background (SwingWorker)...");
        new LoadLaporanWorker(api, jenis, dari, sampai, result -> {
            this.lastResult = result;
            this.lastJenis = jenis;
            this.lastPeriode = dari + " s/d " + sampai;

            view.getTableModel().setResult(result);
            view.getLblSummary().setText(result.getSummary() != null ? result.getSummary() : "-");
            applyTableFilter();
            view.setBusy(false, "Laporan " + jenis + " berhasil dimuat (" + view.getTable().getRowCount() + " baris)");
        }, ex -> {
            view.setBusy(false, "Gagal memuat laporan");
            JOptionPane.showMessageDialog(view, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }).execute();
    }

    private void applyTableFilter() {
        RowSorter<? extends TableModel> sorter = view.getTable().getRowSorter();
        if (!(sorter instanceof TableRowSorter<?> trs)) return;

        List<RowFilter<Object, Object>> filters = new ArrayList<>();
        String status = (String) view.getCbStatus().getSelectedItem();
        if ("servis".equals(view.getActiveJenis()) && status != null && !"Semua".equalsIgnoreCase(status)) {
            filters.add(RowFilter.regexFilter("(?i)^" + Pattern.quote(status) + "$"));
        }
        String keyword = view.getTxtCari().getText().trim();
        if (!keyword.isEmpty()) {
            filters.add(RowFilter.regexFilter("(?i)" + Pattern.quote(keyword)));
        }

        @SuppressWarnings("unchecked")
        TableRowSorter<TableModel> modelSorter = (TableRowSorter<TableModel>) trs;
        modelSorter.setRowFilter(filters.isEmpty() ? null : RowFilter.andFilter(filters));
    }

    private void exportCsv() {
        if (lastResult == null) {
            JOptionPane.showMessageDialog(view, "Tampilkan laporan terlebih dahulu sebelum ekspor.",
                    "Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("laporan_" + lastJenis + ".csv"));
        if (chooser.showSaveDialog(view) != JFileChooser.APPROVE_OPTION) return;

        File target = chooser.getSelectedFile();
        view.setBusy(true, "Mengekspor laporan ke Excel/CSV...");
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                ReportExporter.exportCsv(target, "Laporan " + lastJenis.toUpperCase(), lastPeriode, lastResult);
                return null;
            }

            @Override
            protected void done() {
                view.setBusy(false, "Ekspor selesai: " + target.getName());
                try {
                    get();
                    JOptionPane.showMessageDialog(view, "Laporan berhasil disimpan ke:\n" + target.getAbsolutePath(),
                            "Sukses", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(view, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void cetakLaporan() {
        if (lastResult == null) {
            JOptionPane.showMessageDialog(view, "Tampilkan laporan terlebih dahulu sebelum mencetak.",
                    "Info", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            MessageFormat header = new MessageFormat("Craftek Computer - Laporan " + lastJenis.toUpperCase() + " (" + lastPeriode + ")");
            MessageFormat footer = new MessageFormat(lastResult.getSummary() != null ? lastResult.getSummary() : "Halaman {0}");
            view.getTable().print(JTable.PrintMode.FIT_WIDTH, header, footer);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(view, "Gagal mencetak: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
