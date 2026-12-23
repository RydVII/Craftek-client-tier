package view;

import model.BarangOption;
import model.PelangganOption;
import net.miginfocom.swing.MigLayout;
import view.tablemodel.DetailPenjualanTableModel;
import view.tablemodel.PenjualanTableModel;

import javax.swing.*;
import java.awt.*;

public class PenjualanPanel extends JPanel {
    private final JComboBox<PelangganOption> cbPelanggan = new JComboBox<>();
    private final JComboBox<String> cbMetode = new JComboBox<>(new String[]{"TUNAI", "TRANSFER", "QRIS"});
    private final JComboBox<BarangOption> cbBarang = new JComboBox<>();
    private final JSpinner spJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final JButton btnTambahItem = new JButton("Tambah");
    private final JButton btnHapusItem = new JButton("Hapus Item");
    private final JButton btnSimpan = new JButton("Simpan Penjualan");
    private final JButton btnRefresh = new JButton("Refresh");
    private final JButton btnLihatDetail = new JButton("Lihat Detail");
    private final JButton btnBatalkan = new JButton("Batalkan");

    private final JLabel lblTotalKeranjang = new JLabel("Total: Rp 0");
    private final JLabel lblStatus = new JLabel("Siap");

    private final DetailPenjualanTableModel keranjangModel = new DetailPenjualanTableModel();
    private final JTable tblKeranjang = new JTable(keranjangModel);

    private final PenjualanTableModel penjualanModel = new PenjualanTableModel();
    private final JTable tblPenjualan = new JTable(penjualanModel);

    public PenjualanPanel() {
        setBackground(Color.WHITE);
        setLayout(new MigLayout("fill, insets 0", "[grow]", "[][grow]"));

        JPanel formPanel = new JPanel(new MigLayout("fillx, wrap 4, insets 12", "[][grow][][grow]", "[]6[]"));
        formPanel.setBackground(UiTheme.CARD_BG);
        formPanel.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER_COLOR, 1, true));

        UiTheme.styleButton(btnTambahItem, UiTheme.NAVY, Color.WHITE);

        formPanel.add(new JLabel("Pelanggan:"));
        formPanel.add(cbPelanggan, "growx, h 30!");
        formPanel.add(new JLabel("Metode:"));
        formPanel.add(cbMetode, "growx, h 30!");

        formPanel.add(new JLabel("Barang:"));
        formPanel.add(cbBarang, "growx, h 30!");
        formPanel.add(new JLabel("Jumlah:"));
        formPanel.add(spJumlah, "split 2, w 75!, h 30!");
        formPanel.add(btnTambahItem, "growx, h 30!");

        add(formPanel, "growx, gapbottom 10, wrap");

        JPanel keranjangPanel = new JPanel(new MigLayout("fill, insets 8", "[grow]", "[][grow][]"));
        keranjangPanel.setBackground(Color.WHITE);
        JLabel lblKeranjang = new JLabel("Keranjang Belanja");
        lblKeranjang.setFont(lblKeranjang.getFont().deriveFont(Font.BOLD, 14f));
        keranjangPanel.add(lblKeranjang, "wrap");

        UiTheme.styleTable(tblKeranjang);
        tblKeranjang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        keranjangPanel.add(new JScrollPane(tblKeranjang), "grow, wrap");

        lblTotalKeranjang.setFont(lblTotalKeranjang.getFont().deriveFont(Font.BOLD, 15f));
        lblTotalKeranjang.setForeground(UiTheme.NAVY);
        UiTheme.styleButton(btnHapusItem, UiTheme.GRAY_BTN, Color.WHITE);
        UiTheme.styleButton(btnSimpan, UiTheme.GREEN_BTN, Color.WHITE);

        JPanel keranjangAction = new JPanel(new MigLayout("fillx, insets 4 0 0 0", "[grow][][]"));
        keranjangAction.setOpaque(false);
        keranjangAction.add(lblTotalKeranjang, "growx");
        keranjangAction.add(btnHapusItem, "h 32!");
        keranjangAction.add(btnSimpan, "h 32!");
        keranjangPanel.add(keranjangAction, "growx");

        JPanel riwayatPanel = new JPanel(new MigLayout("fill, insets 8", "[grow]", "[][grow][]"));
        riwayatPanel.setBackground(Color.WHITE);
        JLabel lblRiwayat = new JLabel("Riwayat Penjualan");
        lblRiwayat.setFont(lblRiwayat.getFont().deriveFont(Font.BOLD, 14f));
        riwayatPanel.add(lblRiwayat, "wrap");

        UiTheme.styleTable(tblPenjualan);
        tblPenjualan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPenjualan.setAutoCreateRowSorter(true);
        riwayatPanel.add(new JScrollPane(tblPenjualan), "grow, wrap");

        UiTheme.styleButton(btnRefresh, UiTheme.TAB_INACTIVE_BG, UiTheme.TAB_INACTIVE_FG);
        UiTheme.styleButton(btnLihatDetail, UiTheme.NAVY, Color.WHITE);
        UiTheme.styleButton(btnBatalkan, UiTheme.GRAY_BTN, Color.WHITE);

        JPanel riwayatAction = new JPanel(new MigLayout("fillx, insets 4 0 0 0", "[grow][][][]"));
        riwayatAction.setOpaque(false);
        lblStatus.setForeground(Color.GRAY);
        riwayatAction.add(lblStatus, "growx");
        riwayatAction.add(btnRefresh, "h 32!");
        riwayatAction.add(btnLihatDetail, "h 32!");
        riwayatAction.add(btnBatalkan, "h 32!");
        riwayatPanel.add(riwayatAction, "growx");

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, keranjangPanel, riwayatPanel);
        splitPane.setResizeWeight(0.42);
        splitPane.setBorder(null);
        add(splitPane, "grow");
    }

    public JComboBox<PelangganOption> getCbPelanggan() { return cbPelanggan; }
    public JComboBox<String> getCbMetode() { return cbMetode; }
    public JComboBox<BarangOption> getCbBarang() { return cbBarang; }
    public JSpinner getSpJumlah() { return spJumlah; }
    public JButton getBtnTambahItem() { return btnTambahItem; }
    public JButton getBtnHapusItem() { return btnHapusItem; }
    public JButton getBtnSimpan() { return btnSimpan; }
    public JButton getBtnRefresh() { return btnRefresh; }
    public JButton getBtnLihatDetail() { return btnLihatDetail; }
    public JButton getBtnBatalkan() { return btnBatalkan; }
    public JLabel getLblTotalKeranjang() { return lblTotalKeranjang; }
    public JLabel getLblStatus() { return lblStatus; }
    public DetailPenjualanTableModel getKeranjangModel() { return keranjangModel; }
    public JTable getTblKeranjang() { return tblKeranjang; }
    public PenjualanTableModel getPenjualanModel() { return penjualanModel; }
    public JTable getTblPenjualan() { return tblPenjualan; }

    public void setBusy(boolean busy, String statusText) {
        btnSimpan.setEnabled(!busy);
        btnRefresh.setEnabled(!busy);
        btnLihatDetail.setEnabled(!busy);
        btnBatalkan.setEnabled(!busy);
        lblStatus.setText(statusText);
    }
}
