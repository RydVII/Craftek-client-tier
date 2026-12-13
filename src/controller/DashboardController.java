package controller;

import model.DashboardStats;
import model.Servis;
import model.StatusServis;
import model.gateway.BarangGateway;
import model.gateway.LaporanGateway;
import model.gateway.ServisGateway;
import util.AsyncTask;
import util.Money;
import view.page.DashboardPanel;
import java.time.LocalDate;

/** Controller Beranda: menghitung angka kartu statistik lewat gateway (di background thread). */
public class DashboardController implements Refreshable {

    private final DashboardPanel view;
    private final ServisGateway servis;
    private final BarangGateway barang;
    private final LaporanGateway laporan;

    public DashboardController(DashboardPanel view, ServisGateway servis, BarangGateway barang, LaporanGateway laporan) {
        this.view = view;
        this.servis = servis;
        this.barang = barang;
        this.laporan = laporan;
    }

    @Override
    public void refresh() {
        AsyncTask.run(null, () -> {
            LocalDate today = LocalDate.now();
            int hariIni = 0;
            for (Servis s : servis.findAll()) {
                if (today.equals(s.getTanggalMasuk())) {
                    hariIni++;
                }
            }
            int dikerjakan = servis.findByStatus(StatusServis.DIKERJAKAN).size();
            int menipis = barang.findStokMenipis().size();
            long pendapatan = 0;
            for (Object[] row : laporan.pendapatan(today, today).getRows()) {
                if (row.length > 3 && row[3] instanceof Money) {
                    pendapatan += ((Money) row[3]).getAmount();
                }
            }
            return new DashboardStats(hariIni, dikerjakan, menipis, pendapatan);
        }, view::setStats, ex -> view.setStatsPlaceholder());
    }
}
