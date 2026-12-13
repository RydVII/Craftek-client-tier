package view.component;

import model.table.ListTableModel;
import util.BusyAware;
import view.Theme;
import com.formdev.flatlaf.FlatClientProperties;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import net.miginfocom.swing.MigLayout;

/**
 * Kerangka View untuk satu sub-modul CRUD, mengikuti mockup laporan:
 * judul + tab sub-modul, kotak pencarian, tabel berpaginasi (Prev / Next),
 * lalu kotak "Form ..." di bawah tabel dengan tombol Tambah / Ubah / Hapus / Bersihkan.
 *
 * <p>View hanya menampilkan dan meneruskan event; tidak ada logika bisnis / akses data.
 * Controller mendaftarkan listener tombol dan membaca isian lewat getter pada subclass.</p>
 *
 * <p>Subclass wajib memanggil {@link #initUI()} di akhir konstruktornya.</p>
 */
public abstract class CrudPanel<T> extends JPanel implements BusyAware, HasHeader {

    /** Jumlah baris per halaman pada tabel. */
    private static final int PAGE_SIZE = 10;

    private final PageHeader header;
    private final JTextField txtCari = new JTextField(24);
    private final JButton btnCari = ColorButton.blue("Cari");
    protected final JTable table;
    private final JScrollPane tableScroll;
    private final JLabel lblHalaman = new JLabel(" ");
    private final JButton btnPrev = ColorButton.gray("< Prev");
    private final JButton btnNext = ColorButton.gray("Next >");
    private final RoundedPanel formCard = new RoundedPanel(new BorderLayout(0, 10), Theme.PANEL_GRAY, Theme.BORDER, 12);
    private final JButton btnTambah = ColorButton.green("Tambah");
    private final JButton btnUbah = ColorButton.blue("Ubah");
    private final JButton btnHapus = ColorButton.red("Hapus");
    private final JButton btnReset = ColorButton.gray("Bersihkan");
    private final String title;

    private ListTableModel<T> pagedModel;
    private boolean busy;
    private boolean editMode;

    protected CrudPanel(String title, String subtitle) {
        super(new BorderLayout(0, 10));
        this.title = title;
        setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        header = new PageHeader(title, subtitle);
        table = createTable();
        Theme.styleTable(table);
        tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        txtCari.addActionListener(e -> btnCari.doClick());
    }

    /** Subclass dapat mengganti JTable (mis. untuk pewarnaan baris). */
    protected JTable createTable() {
        return new JTable();
    }

    /** Isi form (komponen isian) milik sub-modul; gunakan {@link FormGrid}. */
    protected abstract JComponent createFormContent();

    /** Mengosongkan isian form ke kondisi data baru. */
    public abstract void clearForm();

    /** Menampilkan data terpilih pada form. */
    public abstract void fillForm(T entity);

    @Override
    public PageHeader getHeader() {
        return header;
    }

    /** Wajib dipanggil subclass setelah seluruh field-nya dibuat. */
    protected final void initUI() {
        // --- atas: judul/tab + pencarian
        txtCari.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Cari data ...");
        txtCari.setPreferredSize(new Dimension(300, 30));
        JPanel toolbar = new JPanel(new MigLayout("insets 0, gap 6"));
        toolbar.add(txtCari);
        toolbar.add(btnCari);
        JPanel north = new JPanel(new BorderLayout(0, 4));
        north.add(header, BorderLayout.NORTH);
        north.add(toolbar, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        // --- tengah: tabel + paginasi
        lblHalaman.setForeground(Theme.MUTED);
        lblHalaman.setFont(lblHalaman.getFont().deriveFont(11f));
        JPanel pagerButtons = new JPanel(new MigLayout("insets 0, gap 6"));
        pagerButtons.add(btnPrev);
        pagerButtons.add(btnNext);
        JPanel pager = new JPanel(new BorderLayout());
        pager.add(lblHalaman, BorderLayout.WEST);
        pager.add(pagerButtons, BorderLayout.EAST);
        JPanel center = new JPanel(new BorderLayout(0, 6));
        center.add(tableScroll, BorderLayout.CENTER);
        center.add(pager, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        btnPrev.addActionListener(e -> {
            if (pagedModel != null) {
                pagedModel.prevPage();
            }
        });
        btnNext.addActionListener(e -> {
            if (pagedModel != null) {
                pagedModel.nextPage();
            }
        });

        // --- bawah: kotak form
        JLabel lblForm = new JLabel("Form " + title.replaceFirst("^(Data|Daftar) ", ""));
        lblForm.setFont(lblForm.getFont().deriveFont(Font.BOLD, 14f));
        JPanel buttons = new JPanel(new MigLayout("insets 0, gap 8"));
        buttons.setOpaque(false);
        buttons.add(btnTambah);
        buttons.add(btnUbah);
        buttons.add(btnHapus);
        buttons.add(btnReset);
        formCard.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        formCard.add(lblForm, BorderLayout.NORTH);
        formCard.add(createFormContent(), BorderLayout.CENTER);
        formCard.add(buttons, BorderLayout.SOUTH);
        add(formCard, BorderLayout.SOUTH);

        setEditMode(false);
    }

    // ------------------------------------------------------------------ API untuk Controller

    public void setTableModel(ListTableModel<T> model) {
        pagedModel = model;
        model.setPageSize(PAGE_SIZE);
        table.setModel(model);
        Theme.applyColumnWidths(table, model);
        model.addTableModelListener(e -> updatePager());
        updatePager();
    }

    private void updatePager() {
        if (pagedModel == null) {
            return;
        }
        lblHalaman.setText("Halaman " + (pagedModel.getPage() + 1) + " dari " + pagedModel.getPageCount()
                + "   |   " + pagedModel.getTotalRows() + " data");
        refreshButtons();
    }

    public String getKeyword() {
        return txtCari.getText().trim();
    }

    public int getSelectedModelRow() {
        int view = table.getSelectedRow();
        return view < 0 ? -1 : table.convertRowIndexToModel(view);
    }

    public void clearSelection() {
        table.clearSelection();
    }

    public void addSelectionListener(Runnable listener) {
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                listener.run();
            }
        });
    }

    public void addCariListener(ActionListener l) { btnCari.addActionListener(l); }

    public void addTambahListener(ActionListener l) { btnTambah.addActionListener(l); }

    public void addUbahListener(ActionListener l) { btnUbah.addActionListener(l); }

    public void addHapusListener(ActionListener l) { btnHapus.addActionListener(l); }

    public void addResetListener(ActionListener l) { btnReset.addActionListener(l); }

    /** true = ada data terpilih (Ubah / Hapus aktif), false = mode data baru (Tambah aktif). */
    public void setEditMode(boolean editMode) {
        this.editMode = editMode;
        refreshButtons();
    }

    @Override
    public void setBusy(boolean busy) {
        this.busy = busy;
        header.setBusy(busy);
        setCursor(busy ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : Cursor.getDefaultCursor());
        refreshButtons();
    }

    private void refreshButtons() {
        btnTambah.setEnabled(!busy && !editMode);
        btnUbah.setEnabled(!busy && editMode);
        btnHapus.setEnabled(!busy && editMode);
        btnReset.setEnabled(!busy);
        btnCari.setEnabled(!busy);
        btnPrev.setEnabled(!busy && pagedModel != null && pagedModel.hasPrevPage());
        btnNext.setEnabled(!busy && pagedModel != null && pagedModel.hasNextPage());
    }

    // ------------------------------------------------------------------ Dialog

    public void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Periksa Isian", JOptionPane.WARNING_MESSAGE);
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Gagal", JOptionPane.ERROR_MESSAGE);
    }

    public boolean confirm(String message) {
        return JOptionPane.showConfirmDialog(this, message, "Konfirmasi", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    // ------------------------------------------------------------------ Helper untuk subclass

    protected static JTextField readOnlyField(String text) {
        JTextField f = new JTextField(text);
        f.setEditable(false);
        f.setFocusable(false);
        return f;
    }
}
