package view.page;

import model.Barang;
import model.Layanan;
import model.StatusServis;
import model.table.DetailServisTableModel;
import model.table.ServisTableModel;
import util.BusyAware;
import util.Format;
import view.Theme;
import view.component.ColorButton;
import view.component.Combos;
import view.component.Dialogs;
import view.component.FormPanel;
import view.component.OptionRenderers;
import view.component.HasHeader;
import view.component.PageHeader;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;

/**
 * View sub-modul "Proses Servis" (Menu Servis): memilih servis, menambah layanan / suku cadang,
 * lalu mengubah status pengerjaan.
 */
public class ProsesServisPanel extends JPanel implements BusyAware, HasHeader {

    private static final String SEMUA = "Semua status";

    private final PageHeader header = new PageHeader("Proses Servis", "Catat layanan & suku cadang yang dipakai, lalu ubah status pengerjaan");
    private final JComboBox<Object> cmbFilter = new JComboBox<>();
    private final JButton btnRefresh = ColorButton.of("Muat Ulang");
    private final JTable tblServis = new JTable();
    private final JTable tblDetail = new JTable();
    private final JLabel lblInfo = new JLabel("Pilih servis pada tabel di atas.");
    private final JLabel lblTotal = new JLabel("Total biaya: " + Format.rupiah(0));
    private final JComboBox<Layanan> cmbLayanan = new JComboBox<>();
    private final JComboBox<Barang> cmbBarang = new JComboBox<>();
    private final JSpinner spnJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final JButton btnTambahDetail = ColorButton.of("Tambah Detail");
    private final JButton btnHapusDetail = ColorButton.of("Hapus Detail");
    private final JButton btnMulai = ColorButton.of("Mulai Dikerjakan");
    private final JButton btnSelesai = ColorButton.of("Tandai Selesai");

    private boolean busy;
    private boolean canEditDetail;
    private boolean canStart;
    private boolean canFinish;
    private boolean hasDetailSelection;

    public ProsesServisPanel() {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        cmbFilter.addItem(SEMUA);
        for (StatusServis s : StatusServis.values()) {
            cmbFilter.addItem(s);
        }
        cmbBarang.setRenderer(OptionRenderers.barang("— tanpa suku cadang —"));
        Theme.styleTable(tblServis);
        Theme.styleTable(tblDetail);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        toolbar.add(new JLabel("Tampilkan status:"));
        toolbar.add(cmbFilter);
        toolbar.add(btnRefresh);
        JPanel north = new JPanel(new BorderLayout());
        north.add(header, BorderLayout.NORTH);
        north.add(toolbar, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        // --- bagian bawah: detail + form tambah detail
        FormPanel form = new FormPanel();
        form.addRow("Layanan *", cmbLayanan);
        form.addRow("Suku cadang", cmbBarang);
        form.addRow("Jumlah", spnJumlah);
        JPanel formButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 6));
        formButtons.add(btnTambahDetail);
        formButtons.add(btnHapusDetail);
        JPanel formCard = new JPanel(new BorderLayout());
        formCard.setBorder(BorderFactory.createTitledBorder("Tambah layanan / suku cadang"));
        formCard.add(form.done(), BorderLayout.CENTER);
        formCard.add(formButtons, BorderLayout.SOUTH);

        JSplitPane detailSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(tblDetail), formCard);
        detailSplit.setResizeWeight(0.65);
        detailSplit.setBorder(null);

        lblInfo.setFont(lblInfo.getFont().deriveFont(Font.BOLD));
        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 14f));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        actions.add(lblTotal);
        actions.add(btnMulai);
        actions.add(btnSelesai);

        JPanel bottom = new JPanel(new BorderLayout(0, 6));
        bottom.add(lblInfo, BorderLayout.NORTH);
        bottom.add(detailSplit, BorderLayout.CENTER);
        bottom.add(actions, BorderLayout.SOUTH);

        JPanel top = new JPanel(new BorderLayout());
        top.add(new JScrollPane(tblServis), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, top, bottom);
        split.setResizeWeight(0.42);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);

        tblDetail.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                hasDetailSelection = tblDetail.getSelectedRow() >= 0;
                refreshButtons();
            }
        });
        refreshButtons();
    }

    // ------------------------------------------------------------------ API untuk Controller

    public void setServisModel(ServisTableModel m) {
        tblServis.setModel(m);
        Theme.applyColumnWidths(tblServis, m);
    }

    public void setDetailModel(DetailServisTableModel m) {
        tblDetail.setModel(m);
        Theme.applyColumnWidths(tblDetail, m);
    }

    /** @return status terpilih, atau null untuk "Semua status". */
    public StatusServis getFilterStatus() {
        Object o = cmbFilter.getSelectedItem();
        return o instanceof StatusServis ? (StatusServis) o : null;
    }

    public void addFilterListener(ActionListener l) {
        cmbFilter.addActionListener(l);
        btnRefresh.addActionListener(l);
    }

    public int getSelectedServisRow() {
        int v = tblServis.getSelectedRow();
        return v < 0 ? -1 : tblServis.convertRowIndexToModel(v);
    }

    public void selectServisRow(int modelRow) {
        int v = tblServis.convertRowIndexToView(modelRow);
        if (v >= 0) {
            tblServis.setRowSelectionInterval(v, v);
        }
    }

    public int getSelectedDetailRow() {
        int v = tblDetail.getSelectedRow();
        return v < 0 ? -1 : tblDetail.convertRowIndexToModel(v);
    }

    public void addServisSelectionListener(Runnable r) {
        tblServis.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                r.run();
            }
        });
    }

    public void setServisInfo(String text) { lblInfo.setText(text); }

    public void setTotal(long total) { lblTotal.setText("Total biaya: " + Format.rupiah(total)); }

    /** Mengatur tombol sesuai status servis terpilih. */
    public void setActionState(boolean canEditDetail, boolean canStart, boolean canFinish) {
        this.canEditDetail = canEditDetail;
        this.canStart = canStart;
        this.canFinish = canFinish;
        refreshButtons();
    }

    public void setLayananOptions(List<Layanan> items) { Combos.setOptions(cmbLayanan, items, false); }

    public void setBarangOptions(List<Barang> items) { Combos.setOptions(cmbBarang, items, true); }

    public Layanan getLayanan() { return Combos.selected(cmbLayanan); }

    /** @return barang terpilih, atau null bila tanpa suku cadang. */
    public Barang getBarang() { return Combos.selected(cmbBarang); }

    public int getJumlah() { return (Integer) spnJumlah.getValue(); }

    public void resetDetailForm() {
        spnJumlah.setValue(1);
        if (cmbBarang.getItemCount() > 0) {
            cmbBarang.setSelectedIndex(0);
        }
    }

    public void addTambahDetailListener(ActionListener l) { btnTambahDetail.addActionListener(l); }

    public void addHapusDetailListener(ActionListener l) { btnHapusDetail.addActionListener(l); }

    public void addMulaiListener(ActionListener l) { btnMulai.addActionListener(l); }

    public void addSelesaiListener(ActionListener l) { btnSelesai.addActionListener(l); }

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
        cmbFilter.setEnabled(!busy);
        btnTambahDetail.setEnabled(!busy && canEditDetail);
        btnHapusDetail.setEnabled(!busy && canEditDetail && hasDetailSelection);
        btnMulai.setEnabled(!busy && canStart);
        btnSelesai.setEnabled(!busy && canFinish);
    }

    public void showInfo(String m) { Dialogs.info(this, m); }

    public void showWarning(String m) { Dialogs.warning(this, m); }

    public void showError(String m) { Dialogs.error(this, m); }

    public boolean confirm(String m) { return Dialogs.confirm(this, m); }
}
