package controller;

import model.gateway.GatewayException;
import model.gateway.LaporanGateway;
import model.ReportTable;
import util.AsyncTask;
import util.CsvExporter;
import util.ValidationException;
import util.Validator;
import view.page.LaporanPanel;
import view.page.ReportTabPanel;
import java.io.File;
import java.time.LocalDate;

/** Controller menu Laporan Riwayat (Servis, Penjualan, Pendapatan, Stok). */
public class LaporanController implements Refreshable {

    @FunctionalInterface
    private interface Query {
        ReportTable run(LocalDate dari, LocalDate sampai) throws GatewayException;
    }

    private final LaporanPanel view;
    private final ReportTabPanel[] tabs;
    private final Query[] queries;
    private final String[] fileNames = {"riwayat-servis", "riwayat-penjualan", "pendapatan", "riwayat-stok"};

    public LaporanController(LaporanPanel view, LaporanGateway gateway) {
        this.view = view;
        this.tabs = new ReportTabPanel[]{view.getServis(), view.getPenjualan(), view.getPendapatan(), view.getStok()};
        this.queries = new Query[]{gateway::riwayatServis, gateway::riwayatPenjualan, gateway::pendapatan, gateway::riwayatStok};
        for (int i = 0; i < tabs.length; i++) {
            final int index = i;
            tabs[i].addTampilListener(e -> tampilkan(index));
            tabs[i].addCsvListener(e -> eksporCsv(index));
        }
        view.addTabChangeListener(() -> tampilkan(view.getSelectedTab()));
    }

    /** Menampilkan tab tertentu dan langsung memuat datanya. */
    public void showTab(int index) {
        boolean sama = view.getSelectedTab() == index;
        view.selectTab(index);
        if (sama) {
            tampilkan(index);
        }
    }

    @Override
    public void refresh() {
        tampilkan(view.getSelectedTab());
    }

    private void tampilkan(int index) {
        ReportTabPanel tab = tabs[index];
        final LocalDate dari;
        final LocalDate sampai;
        try {
            dari = Validator.date("Tanggal dari", tab.getDari(), true);
            sampai = Validator.date("Tanggal sampai", tab.getSampai(), true);
        } catch (ValidationException ex) {
            tab.showWarning(ex.getMessage());
            return;
        }
        AsyncTask.run(tab, () -> queries[index].run(dari, sampai), tab::showReport,
                ex -> tab.showError(ex.getMessage() == null ? ex.toString() : ex.getMessage()));
    }

    private void eksporCsv(int index) {
        ReportTabPanel tab = tabs[index];
        File file = tab.chooseCsvFile(fileNames[index] + ".csv");
        if (file == null) {
            return;
        }
        AsyncTask.runVoid(tab, () -> CsvExporter.write(file, tab.getTableModel()),
                () -> tab.showInfo("Laporan tersimpan di:\n" + file.getAbsolutePath()),
                ex -> tab.showError("Gagal menyimpan CSV: " + ex.getMessage()));
    }
}
