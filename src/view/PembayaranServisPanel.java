package view;

import model.ServisBelumBayar;
import net.miginfocom.swing.MigLayout;
import view.tablemodel.PembayaranTableModel;

import javax.swing.*;
import java.awt.*;

public class PembayaranServisPanel extends JPanel {
    private final JComboBox<ServisBelumBayar> cbServis = new JComboBox<>();
    private final JLabel lblTotal = new JLabel("Total: Rp 0");

    private final JRadioButton rbTunai = new JRadioButton("Tunai", true);
    private final JRadioButton rbTransfer = new JRadioButton("Transfer");
    private final JRadioButton rbQris = new JRadioButton("QRIS");
    private final ButtonGroup metodeGroup = new ButtonGroup();

    private final JTextField txtUangDiterima = new JTextField();
    private final JTextField txtKembalian = new JTextField("Rp 0");

    private final JButton btnBayar = new JButton("Bayar");
    private final JButton btnCetakNota = new JButton("Cetak Nota");
    private final JButton btnBatal = new JButton("Batal");
    private final JButton btnRefresh = new JButton("Refresh");
    private final JButton btnBatalkan = new JButton("Batalkan Transaksi");
    private final JLabel lblStatus = new JLabel("Siap");

    private final PembayaranTableModel tableModel = new PembayaranTableModel();
    private final JTable table = new JTable(tableModel);

    public PembayaranServisPanel() {
        setBackground(Color.WHITE);
        setLayout(new MigLayout("fill, insets 0", "[grow]", "[][][][grow][][][]"));

        JLabel lblPilih = new JLabel("Pilih servis yang belum dibayar");
        lblPilih.setFont(lblPilih.getFont().deriveFont(Font.BOLD, 12.5f));
        add(lblPilih, "wrap");

        JPanel topRow = new JPanel(new MigLayout("fillx, insets 0", "[::520, grow][]", "[]"));
        topRow.setOpaque(false);
        topRow.add(cbServis, "growx, h 32!");
        UiTheme.styleButton(btnRefresh, UiTheme.TAB_INACTIVE_BG, UiTheme.TAB_INACTIVE_FG);
        topRow.add(btnRefresh, "h 32!");
        add(topRow, "growx, gapbottom 10, wrap");

        JLabel lblRincian = new JLabel("Riwayat Pembayaran Servis");
        lblRincian.setFont(lblRincian.getFont().deriveFont(Font.BOLD, 15f));
        add(lblRincian, "wrap");

        UiTheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        add(new JScrollPane(table), "grow, hmin 140, wrap");

        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 16f));
        lblTotal.setForeground(UiTheme.NAVY);
        add(lblTotal, "right, gaptop 4, gapbottom 8, wrap");

        // Card pembayaran abu-abu sesuai mockup
        JPanel payCard = new JPanel(new MigLayout("fillx, insets 14 16 14 16, wrap 2", "[grow][grow]", "[]6[]10[]4[]12[]"));
        payCard.setBackground(UiTheme.CARD_BG);
        payCard.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER_COLOR, 1, true));

        JLabel lblMetode = new JLabel("Metode bayar");
        lblMetode.setFont(lblMetode.getFont().deriveFont(Font.BOLD, 12.5f));
        payCard.add(lblMetode, "span 2");

        metodeGroup.add(rbTunai);
        metodeGroup.add(rbTransfer);
        metodeGroup.add(rbQris);
        rbTunai.setOpaque(false);
        rbTransfer.setOpaque(false);
        rbQris.setOpaque(false);

        JPanel radioRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        radioRow.setOpaque(false);
        radioRow.add(rbTunai);
        radioRow.add(rbTransfer);
        radioRow.add(rbQris);
        payCard.add(radioRow, "span 2");

        JLabel lblUang = new JLabel("Uang diterima");
        lblUang.setFont(lblUang.getFont().deriveFont(Font.BOLD, 12f));
        JLabel lblKembali = new JLabel("Kembalian");
        lblKembali.setFont(lblKembali.getFont().deriveFont(Font.BOLD, 12f));
        payCard.add(lblUang);
        payCard.add(lblKembali);

        txtKembalian.setEditable(false);
        txtKembalian.setBackground(Color.WHITE);
        payCard.add(txtUangDiterima, "growx, h 32!");
        payCard.add(txtKembalian, "growx, h 32!");

        UiTheme.styleButton(btnBayar, UiTheme.GREEN_BTN, Color.WHITE);
        UiTheme.styleButton(btnCetakNota, UiTheme.NAVY, Color.WHITE);
        UiTheme.styleButton(btnBatal, UiTheme.GRAY_BTN, Color.WHITE);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.setOpaque(false);
        btnBayar.setPreferredSize(new Dimension(110, 34));
        btnCetakNota.setPreferredSize(new Dimension(120, 34));
        btnBatal.setPreferredSize(new Dimension(95, 34));
        btnRow.add(btnBayar);
        btnRow.add(btnCetakNota);
        btnRow.add(btnBatal);
        payCard.add(btnRow, "span 2");

        add(payCard, "growx, wrap");

        JPanel footer = new JPanel(new MigLayout("fillx, insets 6 0 0 0", "[grow][]"));
        footer.setOpaque(false);
        lblStatus.setForeground(Color.GRAY);
        UiTheme.styleButton(btnBatalkan, UiTheme.GRAY_BTN, Color.WHITE);
        footer.add(lblStatus, "growx");
        footer.add(btnBatalkan, "right");
        add(footer, "growx");
    }

    public String getSelectedMetode() {
        if (rbTransfer.isSelected()) return "TRANSFER";
        if (rbQris.isSelected()) return "QRIS";
        return "TUNAI";
    }

    public JComboBox<ServisBelumBayar> getCbServis() { return cbServis; }
    public JLabel getLblTotal() { return lblTotal; }
    public JTextField getTxtUangDiterima() { return txtUangDiterima; }
    public JTextField getTxtKembalian() { return txtKembalian; }
    public JButton getBtnBayar() { return btnBayar; }
    public JButton getBtnCetakNota() { return btnCetakNota; }
    public JButton getBtnBatal() { return btnBatal; }
    public JButton getBtnRefresh() { return btnRefresh; }
    public JButton getBtnBatalkan() { return btnBatalkan; }
    public JLabel getLblStatus() { return lblStatus; }
    public PembayaranTableModel getTableModel() { return tableModel; }
    public JTable getTable() { return table; }

    public void setBusy(boolean busy, String statusText) {
        btnBayar.setEnabled(!busy);
        btnRefresh.setEnabled(!busy);
        btnBatalkan.setEnabled(!busy);
        cbServis.setEnabled(!busy);
        lblStatus.setText(statusText);
    }
}
