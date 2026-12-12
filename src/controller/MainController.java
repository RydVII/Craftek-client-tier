package controller;

import config.AppConfig;
import model.gateway.Gateways;
import view.MainFrame;
import view.Page;
import view.page.BarangPanel;
import view.page.DashboardPanel;
import view.page.LaporanPanel;
import view.page.LayananPanel;
import view.page.PelangganPanel;
import view.page.PembayaranServisPanel;
import view.page.PendaftaranServisPanel;
import view.page.PenjualanBarangPanel;
import view.page.PerangkatPanel;
import view.page.ProsesServisPanel;
import view.page.StokMasukPanel;
import view.page.SupplierPanel;
import view.page.TeknisiPanel;
import java.util.HashMap;
import java.util.Map;

/**
 * Controller utama: menyusun menu, membuat halaman (View + Controller) secara lazy
 * saat pertama dibuka, dan memuat ulang data setiap halaman ditampilkan kembali.
 */
public class MainController {

    private final MainFrame frame;
    private final Gateways gw;
    private final Map<String, Refreshable> controllers = new HashMap<>();
    private LaporanController laporan;

    public MainController(MainFrame frame, Gateways gateways) {
        this.frame = frame;
        this.gw = gateways;
    }

    public void start() {
        frame.addPage(Page.BERANDA.getCardKey(), new DashboardPanel(this::open));
        for (Page page : Page.values()) {
            frame.addMenuListener(page, () -> open(page));
        }
        frame.setStatus("Mode data: " + AppConfig.gatewayMode().toUpperCase()
                + "   |   Application-tier: " + AppConfig.appTierUrl());
        open(Page.BERANDA);
    }

    private void open(Page page) {
        String key = page.getCardKey();
        if (page == Page.BERANDA) {
            frame.showPage(key);
            return;
        }
        boolean baru = !controllers.containsKey(key);
        if (baru) {
            create(page);
        }
        frame.showPage(key);
        if (key.equals("laporan")) {
            laporan.showTab(tabIndex(page));
        } else if (!baru) {
            controllers.get(key).refresh(); // halaman lama: muat ulang data terbaru
        }
    }

    private static int tabIndex(Page page) {
        switch (page) {
            case LAPORAN_PENJUALAN: return LaporanPanel.TAB_PENJUALAN;
            case LAPORAN_PENDAPATAN: return LaporanPanel.TAB_PENDAPATAN;
            case LAPORAN_STOK: return LaporanPanel.TAB_STOK;
            default: return LaporanPanel.TAB_SERVIS;
        }
    }

    /** Membuat pasangan View + Controller untuk satu halaman dan mendaftarkannya. */
    private void create(Page page) {
        String key = page.getCardKey();
        switch (key) {
            case "pelanggan": {
                PelangganPanel v = new PelangganPanel();
                PelangganController c = new PelangganController(v, gw.pelanggan);
                register(key, v, c);
                c.init();
                break;
            }
            case "perangkat": {
                PerangkatPanel v = new PerangkatPanel();
                PerangkatController c = new PerangkatController(v, gw.perangkat, gw.pelanggan);
                register(key, v, c);
                c.init();
                break;
            }
            case "layanan": {
                LayananPanel v = new LayananPanel();
                LayananController c = new LayananController(v, gw.layanan);
                register(key, v, c);
                c.init();
                break;
            }
            case "barang": {
                BarangPanel v = new BarangPanel();
                BarangController c = new BarangController(v, gw.barang);
                register(key, v, c);
                c.init();
                break;
            }
            case "stok-masuk": {
                StokMasukPanel v = new StokMasukPanel();
                StokMasukController c = new StokMasukController(v, gw.stokMasuk, gw.supplier, gw.barang);
                register(key, v, c);
                c.init();
                break;
            }
            case "supplier": {
                SupplierPanel v = new SupplierPanel();
                SupplierController c = new SupplierController(v, gw.supplier);
                register(key, v, c);
                c.init();
                break;
            }
            case "pendaftaran-servis": {
                PendaftaranServisPanel v = new PendaftaranServisPanel();
                PendaftaranServisController c = new PendaftaranServisController(v, gw.servis, gw.perangkat, gw.teknisi);
                register(key, v, c);
                c.init();
                break;
            }
            case "proses-servis": {
                ProsesServisPanel v = new ProsesServisPanel();
                ProsesServisController c = new ProsesServisController(v, gw.servis, gw.perangkat, gw.teknisi, gw.layanan, gw.barang);
                register(key, v, c);
                c.init();
                break;
            }
            case "teknisi": {
                TeknisiPanel v = new TeknisiPanel();
                TeknisiController c = new TeknisiController(v, gw.teknisi);
                register(key, v, c);
                c.init();
                break;
            }
            case "pembayaran-servis": {
                PembayaranServisPanel v = new PembayaranServisPanel();
                PembayaranController c = new PembayaranController(v, gw.pembayaran, gw.perangkat, gw.teknisi);
                register(key, v, c);
                c.init();
                break;
            }
            case "penjualan-barang": {
                PenjualanBarangPanel v = new PenjualanBarangPanel();
                PenjualanController c = new PenjualanController(v, gw.penjualan, gw.pelanggan, gw.barang);
                register(key, v, c);
                c.init();
                break;
            }
            case "laporan": {
                LaporanPanel v = new LaporanPanel();
                laporan = new LaporanController(v, gw.laporan);
                register(key, v, laporan);
                break;
            }
            default:
                throw new IllegalArgumentException("Halaman belum terdaftar: " + key);
        }
    }

    private void register(String key, javax.swing.JComponent view, Refreshable controller) {
        frame.addPage(key, view);
        controllers.put(key, controller);
    }
}
