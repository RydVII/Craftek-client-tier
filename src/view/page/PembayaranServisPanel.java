package view.page;

import model.MetodeBayar;
import model.table.PembayaranTableModel;
import model.table.ServisTableModel;
import util.BusyAware;
import util.Format;
import view.Theme;
import view.component.ColorButton;
import view.component.Dialogs;
import view.component.FormPanel;
import view.component.HasHeader;
import view.component.PageHeader;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;

/** View sub-modul "Pembayaran Servis" (Menu Pembayaran). */
public class PembayaranServisPanel extends JPanel implements BusyAware, HasHeader {

    private final PageHeader header = new PageHeader("Pembayaran Servis", "Servis berstatus Selesai yang belum dibayar");
    private final JTable tblServis = new JTable();
    private final JTable tblRiwayat = new JTable();
    private final JLabel lblServis = new JLabel("-");
    private final JLabel lblTagihan = new JLabel(Format.rupiah(0));
    private final JComboBox<MetodeBayar> cmbMetode = new JComboBox<>(MetodeBayar.values());
    private final JButton btnBayar = ColorButton.of("Proses Pembayaran");
    private final JButton btnRefresh = ColorButton.of("Muat Ulang");
    private final JButton btnBatalkan = ColorButton.of("Batalkan Pembayaran");

    private boolean busy;
    private boolean servisSelected;
    private boolean riwayatSelected;

    public PembayaranServisPanel() {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        Theme.styleTable(tblServis);
        Theme.styleTable(tblRiwayat);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        toolbar.add(btnRefresh);
        JPanel north = new JPanel(new BorderLayout());
        north.add(header, BorderLayout.NORTH);
        north.add(toolbar, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        lblTagihan.setFont(lblTagihan.getFont().deriveFont(Font.BOLD, 20f));
        lblTagihan.setForeground(Theme.PRIMARY);
        FormPanel form = new FormPanel();
        form.addRow("Servis", lblServis);
        form.addRow("Total tagihan", lblTagihan);
        form.addRow("Metode bayar", cmbMetode);
        JPanel formButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 6));
        formButtons.add(btnBayar);
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createTitledBorder("Pembayaran"));
        card.setPreferredSize(new Dimension(320, 10));
        card.add(form.done(), BorderLayout.CENTER);
        card.add(formButtons, BorderLayout.SOUTH);

        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setBorder(BorderFactory.createTitledBorder("Menunggu pembayaran"));
        top.add(new JScrollPane(tblServis), BorderLayout.CENTER);
        top.add(card, BorderLayout.EAST);

        JPanel bottom = new JPanel(new BorderLayout(0, 4));
        bottom.setBorder(BorderFactory.createTitledBorder("Riwayat pembayaran"));
        bottom.add(new JScrollPane(tblRiwayat), BorderLayout.CENTER);
        JPanel bottomButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        bottomButtons.add(btnBatalkan);
        bottom.add(bottomButtons, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, top, bottom);
        split.setResizeWeight(0.5);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);

        tblRiwayat.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                riwayatSelected = tblRiwayat.getSelectedRow() >= 0;
                refreshButtons();
            }
        });
        refreshButtons();
    }

    public void setServisModel(ServisTableModel m) {
        tblServis.setModel(m);
        Theme.applyColumnWidths(tblServis, m);
    }

    public void setRiwayatModel(PembayaranTableModel m) {
        tblRiwayat.setModel(m);
        Theme.applyColumnWidths(tblRiwayat, m);
    }

    public int getSelectedServisRow() {
        int v = tblServis.getSelectedRow();
        return v < 0 ? -1 : tblServis.convertRowIndexToModel(v);
    }

    public int getSelectedRiwayatRow() {
        int v = tblRiwayat.getSelectedRow();
        return v < 0 ? -1 : tblRiwayat.convertRowIndexToModel(v);
    }

    public void addServisSelectionListener(Runnable r) {
        tblServis.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                r.run();
            }
        });
    }

    public void showTagihan(String idServis, long total) {
        lblServis.setText(idServis == null ? "-" : idServis);
        lblTagihan.setText(Format.rupiah(total));
        servisSelected = idServis != null;
        refreshButtons();
    }

    public MetodeBayar getMetode() { return (MetodeBayar) cmbMetode.getSelectedItem(); }

    public void addRefreshListener(ActionListener l) { btnRefresh.addActionListener(l); }

    public void addBayarListener(ActionListener l) { btnBayar.addActionListener(l); }

    public void addBatalkanListener(ActionListener l) { btnBatalkan.addActionListener(l); }

    @Override
    public PageHeader getHeader() { return header; }

    @Override
    public void setBusy(boolean busy) {
        this.busy = busy;
        header.setBusy(busy);
        setCursor(busy ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : Cursor.getDefaultCursor());
        refreshButtons();
    }

    private void refreshButtons() {
        btnRefresh.setEnabled(!busy);
        btnBayar.setEnabled(!busy && servisSelected);
        btnBatalkan.setEnabled(!busy && riwayatSelected);
    }

    public void showInfo(String m) { Dialogs.info(this, m); }

    public void showWarning(String m) { Dialogs.warning(this, m); }

    public void showError(String m) { Dialogs.error(this, m); }

    public boolean confirm(String m) { return Dialogs.confirm(this, m); }
}
