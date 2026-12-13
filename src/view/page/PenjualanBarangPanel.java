package view.page;

import model.Barang;
import model.MetodeBayar;
import model.Pelanggan;
import model.table.KeranjangTableModel;
import model.table.PenjualanTableModel;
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
import java.awt.Dimension;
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

/** View sub-modul "Penjualan Barang" (Menu Pembayaran): keranjang + riwayat penjualan. */
public class PenjualanBarangPanel extends JPanel implements BusyAware, HasHeader {

    private final PageHeader header = new PageHeader("Penjualan Barang", "Jual laptop, sparepart, dan aksesoris langsung dari counter");
    private final JTable tblKeranjang = new JTable();
    private final JTable tblRiwayat = new JTable();
    private final JComboBox<Pelanggan> cmbPelanggan = new JComboBox<>();
    private final JComboBox<Barang> cmbBarang = new JComboBox<>();
    private final JSpinner spnJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final JComboBox<MetodeBayar> cmbMetode = new JComboBox<>(MetodeBayar.values());
    private final JLabel lblTotal = new JLabel(Format.rupiah(0));
    private final JButton btnTambah = ColorButton.of("Tambah ke Keranjang");
    private final JButton btnHapusItem = ColorButton.of("Hapus Item");
    private final JButton btnKosongkan = ColorButton.of("Kosongkan");
    private final JButton btnSimpan = ColorButton.of("Simpan Penjualan");
    private final JButton btnRefresh = ColorButton.of("Muat Ulang");
    private final JButton btnBatalkan = ColorButton.of("Batalkan Penjualan");

    private boolean busy;
    private boolean keranjangTerisi;
    private boolean itemSelected;
    private boolean riwayatSelected;

    public PenjualanBarangPanel() {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        cmbPelanggan.setRenderer(OptionRenderers.withEmptyText("Pelanggan umum"));
        cmbBarang.setRenderer(OptionRenderers.barang(""));
        Theme.styleTable(tblKeranjang);
        Theme.styleTable(tblRiwayat);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        toolbar.add(btnRefresh);
        JPanel north = new JPanel(new BorderLayout());
        north.add(header, BorderLayout.NORTH);
        north.add(toolbar, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        // --- form transaksi (kanan)
        FormPanel form = new FormPanel();
        form.addRow("Pelanggan", cmbPelanggan);
        form.addRow("Barang *", cmbBarang);
        form.addRow("Jumlah", spnJumlah);
        JPanel addBtn = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 4));
        addBtn.add(btnTambah);
        JPanel formCard = new JPanel(new BorderLayout());
        formCard.setBorder(BorderFactory.createTitledBorder("Input barang"));
        formCard.setPreferredSize(new Dimension(380, 10));
        formCard.add(form.done(), BorderLayout.CENTER);
        formCard.add(addBtn, BorderLayout.SOUTH);

        // --- keranjang (tengah)
        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 18f));
        lblTotal.setForeground(Theme.PRIMARY);
        JPanel pay = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        pay.add(btnHapusItem);
        pay.add(btnKosongkan);
        pay.add(new JLabel("Metode:"));
        pay.add(cmbMetode);
        pay.add(new JLabel("Total:"));
        pay.add(lblTotal);
        pay.add(btnSimpan);
        JPanel cart = new JPanel(new BorderLayout(0, 4));
        cart.setBorder(BorderFactory.createTitledBorder("Keranjang"));
        cart.add(new JScrollPane(tblKeranjang), BorderLayout.CENTER);
        cart.add(pay, BorderLayout.SOUTH);

        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.add(cart, BorderLayout.CENTER);
        top.add(formCard, BorderLayout.EAST);

        // --- riwayat (bawah)
        JPanel riwayat = new JPanel(new BorderLayout(0, 4));
        riwayat.setBorder(BorderFactory.createTitledBorder("Riwayat penjualan"));
        riwayat.add(new JScrollPane(tblRiwayat), BorderLayout.CENTER);
        JPanel rb = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        rb.add(btnBatalkan);
        riwayat.add(rb, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, top, riwayat);
        split.setResizeWeight(0.55);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);

        tblKeranjang.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                itemSelected = tblKeranjang.getSelectedRow() >= 0;
                refreshButtons();
            }
        });
        tblRiwayat.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                riwayatSelected = tblRiwayat.getSelectedRow() >= 0;
                refreshButtons();
            }
        });
        refreshButtons();
    }

    public void setKeranjangModel(KeranjangTableModel m) {
        tblKeranjang.setModel(m);
        Theme.applyColumnWidths(tblKeranjang, m);
    }

    public void setRiwayatModel(PenjualanTableModel m) {
        tblRiwayat.setModel(m);
        Theme.applyColumnWidths(tblRiwayat, m);
    }

    public void setPelangganOptions(List<Pelanggan> items) { Combos.setOptions(cmbPelanggan, items, true); }

    public void setBarangOptions(List<Barang> items) { Combos.setOptions(cmbBarang, items, false); }

    /** @return pelanggan terpilih, atau null untuk pelanggan umum. */
    public Pelanggan getPelanggan() { return Combos.selected(cmbPelanggan); }

    public Barang getBarang() { return Combos.selected(cmbBarang); }

    public int getJumlah() { return (Integer) spnJumlah.getValue(); }

    public MetodeBayar getMetode() { return (MetodeBayar) cmbMetode.getSelectedItem(); }

    public int getSelectedItemRow() {
        int v = tblKeranjang.getSelectedRow();
        return v < 0 ? -1 : tblKeranjang.convertRowIndexToModel(v);
    }

    public int getSelectedRiwayatRow() {
        int v = tblRiwayat.getSelectedRow();
        return v < 0 ? -1 : tblRiwayat.convertRowIndexToModel(v);
    }

    public void showTotal(long total, boolean adaItem) {
        lblTotal.setText(Format.rupiah(total));
        keranjangTerisi = adaItem;
        refreshButtons();
    }

    public void resetInput() {
        spnJumlah.setValue(1);
        cmbPelanggan.setSelectedIndex(cmbPelanggan.getItemCount() > 0 ? 0 : -1);
    }

    public void addRefreshListener(ActionListener l) { btnRefresh.addActionListener(l); }

    public void addTambahListener(ActionListener l) { btnTambah.addActionListener(l); }

    public void addHapusItemListener(ActionListener l) { btnHapusItem.addActionListener(l); }

    public void addKosongkanListener(ActionListener l) { btnKosongkan.addActionListener(l); }

    public void addSimpanListener(ActionListener l) { btnSimpan.addActionListener(l); }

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
        btnTambah.setEnabled(!busy);
        btnHapusItem.setEnabled(!busy && itemSelected);
        btnKosongkan.setEnabled(!busy && keranjangTerisi);
        btnSimpan.setEnabled(!busy && keranjangTerisi);
        btnBatalkan.setEnabled(!busy && riwayatSelected);
    }

    public void showInfo(String m) { Dialogs.info(this, m); }

    public void showWarning(String m) { Dialogs.warning(this, m); }

    public void showError(String m) { Dialogs.error(this, m); }

    public boolean confirm(String m) { return Dialogs.confirm(this, m); }
}
