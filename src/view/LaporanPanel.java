package view;

import net.miginfocom.swing.MigLayout;
import view.tablemodel.LaporanTableModel;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

public class LaporanPanel extends JPanel {
    private final Map<String, JButton> tabButtons = new LinkedHashMap<>();
    private String activeJenis = "servis";

    private final JTextField txtDari = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10);
    private final JTextField txtSampai = new JTextField(LocalDate.now().toString(), 10);
    private final JComboBox<String> cbStatus = new JComboBox<>(new String[]{
            "Semua", "Menunggu", "Dikerjakan", "Selesai", "Diambil"
    });
    private final JTextField txtCari = new JTextField();
    private final JButton btnTampilkan = new JButton("Tampilkan");

    private final LaporanTableModel tableModel = new LaporanTableModel();
    private final JTable table = new JTable(tableModel);
    private final JLabel lblSummary = new JLabel("Pilih periode lalu klik Tampilkan.");
    private final JButton btnCetak = new JButton("Cetak / PDF");
    private final JButton btnExportCsv = new JButton("Ekspor Excel");
    private final JLabel lblStatus = new JLabel("Siap");

    public LaporanPanel() {
        setBackground(Color.WHITE);
        setLayout(new MigLayout("fill, insets 20 24 16 24", "[grow]", "[][][][grow][][][]"));

        JLabel title = new JLabel("Laporan Riwayat");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        title.setForeground(new Color(0x0F, 0x17, 0x2A));
        add(title, "wrap");

        // 4 Tab buttons sesuai mockup
        JPanel tabBar = new JPanel(new MigLayout("insets 0, gap 6", "[][][][]", "[]"));
        tabBar.setOpaque(false);
        addTab(tabBar, "servis", "Riwayat Servis");
        addTab(tabBar, "penjualan", "Riwayat Penjualan");
        addTab(tabBar, "pendapatan", "Pendapatan");
        addTab(tabBar, "stok", "Stok Barang");
        add(tabBar, "gaptop 4, gapbottom 12, wrap");

        // Baris Filter sesuai mockup
        JPanel filterPanel = new JPanel(new MigLayout("fillx, insets 0, gap 10 4",
                "[120!][120!][120!][grow][100!]", "[][]"));
        filterPanel.setOpaque(false);

        JLabel l1 = new JLabel("Dari tanggal");
        JLabel l2 = new JLabel("Sampai");
        JLabel l3 = new JLabel("Status");
        JLabel l4 = new JLabel("Pelanggan / no. seri");
        Font lblFont = l1.getFont().deriveFont(Font.BOLD, 12f);
        l1.setFont(lblFont); l2.setFont(lblFont); l3.setFont(lblFont); l4.setFont(lblFont);

        filterPanel.add(l1);
        filterPanel.add(l2);
        filterPanel.add(l3);
        filterPanel.add(l4);
        filterPanel.add(new JLabel(), "wrap");

        txtCari.putClientProperty("JTextField.placeholderText", "Cari ...");
        UiTheme.styleButton(btnTampilkan, UiTheme.NAVY, Color.WHITE);

        filterPanel.add(txtDari, "growx, h 32!");
        filterPanel.add(txtSampai, "growx, h 32!");
        filterPanel.add(cbStatus, "growx, h 32!");
        filterPanel.add(txtCari, "growx, h 32!");
        filterPanel.add(btnTampilkan, "growx, h 32!");

        add(filterPanel, "growx, gapbottom 10, wrap");

        UiTheme.styleTable(table);
        table.setAutoCreateRowSorter(true);
        add(new JScrollPane(table), "grow, wrap");

        lblSummary.setFont(lblSummary.getFont().deriveFont(Font.BOLD, 13f));
        lblSummary.setForeground(UiTheme.NAVY);
        add(lblSummary, "growx, gaptop 6, gapbottom 8, wrap");

        UiTheme.styleButton(btnCetak, UiTheme.GREEN_BTN, Color.WHITE);
        UiTheme.styleButton(btnExportCsv, UiTheme.BLUE_BTN, Color.WHITE);
        btnCetak.setPreferredSize(new Dimension(125, 34));
        btnExportCsv.setPreferredSize(new Dimension(125, 34));

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actionRow.setOpaque(false);
        actionRow.add(btnCetak);
        actionRow.add(btnExportCsv);
        add(actionRow, "wrap");

        lblStatus.setForeground(Color.GRAY);
        add(lblStatus, "growx, gaptop 4");

        setActiveJenis("servis");
    }

    private void addTab(JPanel parent, String key, String label) {
        JButton btn = new JButton(label);
        tabButtons.put(key, btn);
        parent.add(btn);
    }

    public void setActiveJenis(String jenis) {
        this.activeJenis = jenis;
        for (Map.Entry<String, JButton> e : tabButtons.entrySet()) {
            UiTheme.styleTabButton(e.getValue(), e.getKey().equals(jenis));
        }
        cbStatus.setEnabled("servis".equals(jenis));
    }

    public String getActiveJenis() { return activeJenis; }
    public Map<String, JButton> getTabButtons() { return tabButtons; }
    public JTextField getTxtDari() { return txtDari; }
    public JTextField getTxtSampai() { return txtSampai; }
    public JComboBox<String> getCbStatus() { return cbStatus; }
    public JTextField getTxtCari() { return txtCari; }
    public JButton getBtnTampilkan() { return btnTampilkan; }
    public JButton getBtnExportCsv() { return btnExportCsv; }
    public JButton getBtnCetak() { return btnCetak; }
    public LaporanTableModel getTableModel() { return tableModel; }
    public JTable getTable() { return table; }
    public JLabel getLblSummary() { return lblSummary; }
    public JLabel getLblStatus() { return lblStatus; }

    public void setBusy(boolean busy, String statusText) {
        btnTampilkan.setEnabled(!busy);
        btnExportCsv.setEnabled(!busy);
        btnCetak.setEnabled(!busy);
        lblStatus.setText(statusText);
    }
}
