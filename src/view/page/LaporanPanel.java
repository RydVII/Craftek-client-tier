package view.page;

import java.awt.BorderLayout;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

/** View menu "Laporan Riwayat": 4 tab (Servis, Penjualan, Pendapatan, Stok). */
public class LaporanPanel extends JPanel {

    public static final int TAB_SERVIS = 0;
    public static final int TAB_PENJUALAN = 1;
    public static final int TAB_PENDAPATAN = 2;
    public static final int TAB_STOK = 3;

    private final JTabbedPane tabs = new JTabbedPane();
    private final ReportTabPanel servis = new ReportTabPanel("Riwayat Servis", "Daftar servis berdasarkan tanggal masuk");
    private final ReportTabPanel penjualan = new ReportTabPanel("Riwayat Penjualan", "Daftar penjualan barang");
    private final ReportTabPanel pendapatan = new ReportTabPanel("Laporan Pendapatan", "Pendapatan servis + penjualan per hari");
    private final ReportTabPanel stok = new ReportTabPanel("Riwayat Stok", "Riwayat stok masuk dari supplier");

    public LaporanPanel() {
        super(new BorderLayout());
        setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 20, 14, 20));
        tabs.addTab("Servis", servis);
        tabs.addTab("Penjualan", penjualan);
        tabs.addTab("Pendapatan", pendapatan);
        tabs.addTab("Stok", stok);
        add(tabs, BorderLayout.CENTER);
    }

    public ReportTabPanel getServis() { return servis; }

    public ReportTabPanel getPenjualan() { return penjualan; }

    public ReportTabPanel getPendapatan() { return pendapatan; }

    public ReportTabPanel getStok() { return stok; }

    public void selectTab(int index) { tabs.setSelectedIndex(index); }

    public int getSelectedTab() { return tabs.getSelectedIndex(); }

    public void addTabChangeListener(Runnable r) { tabs.addChangeListener(e -> r.run()); }
}
