package view.component;

import model.table.ListTableModel;
import util.BusyAware;
import view.Theme;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;

/**
 * Kerangka View untuk satu sub-modul CRUD: judul, pencarian, tabel, form, dan tombol.
 *
 * <p>View hanya menampilkan dan meneruskan event; tidak ada logika bisnis / akses data.
 * Controller mendaftarkan listener tombol dan membaca isian lewat getter pada subclass.</p>
 *
 * <p><b>Responsif:</b> bila lebar panel &ge; {@value #BREAKPOINT} px, form berada di sisi kanan tabel;
 * bila lebih sempit, form pindah ke bawah tabel.</p>
 *
 * <p>Subclass wajib memanggil {@link #initUI()} di akhir konstruktornya.</p>
 */
public abstract class CrudPanel<T> extends JPanel implements BusyAware {

    private static final int BREAKPOINT = 960;

    private final PageHeader header;
    private final JTextField txtCari = new JTextField(20);
    private final JButton btnCari = new JButton("Cari");
    private final JButton btnRefresh = new JButton("Muat Ulang");
    protected final JTable table;
    private final JScrollPane tableScroll;
    private final JLabel lblJumlah = new JLabel(" ");
    private final JPanel formCard = new JPanel(new BorderLayout());
    private final JButton btnTambah = new JButton("Tambah");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnReset = new JButton("Reset");
    private final String title;

    private boolean busy;
    private boolean editMode;
    private boolean formOnSide = true;
    private boolean placed;

    protected CrudPanel(String title, String subtitle) {
        super(new BorderLayout(10, 10));
        this.title = title;
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        header = new PageHeader(title, subtitle);
        table = createTable();
        Theme.styleTable(table);
        tableScroll = new JScrollPane(table);
        txtCari.addActionListener(e -> btnCari.doClick());
    }

    /** Subclass dapat mengganti JTable (mis. untuk pewarnaan baris). */
    protected JTable createTable() {
        return new JTable();
    }

    /** Isi form (komponen isian) milik sub-modul. */
    protected abstract JComponent createFormContent();

    /** Mengosongkan isian form ke kondisi data baru. */
    public abstract void clearForm();

    /** Menampilkan data terpilih pada form. */
    public abstract void fillForm(T entity);

    /** Wajib dipanggil subclass setelah seluruh field-nya dibuat. */
    protected final void initUI() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        toolbar.add(new JLabel("Pencarian:"));
        toolbar.add(txtCari);
        toolbar.add(btnCari);
        toolbar.add(btnRefresh);
        JPanel north = new JPanel(new BorderLayout());
        north.add(header, BorderLayout.NORTH);
        north.add(toolbar, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 4));
        center.add(tableScroll, BorderLayout.CENTER);
        lblJumlah.setForeground(Theme.MUTED);
        center.add(lblJumlah, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        JScrollPane formScroll = new JScrollPane(createFormContent());
        formScroll.setBorder(null);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 6));
        buttons.add(btnTambah);
        buttons.add(btnUbah);
        buttons.add(btnHapus);
        buttons.add(btnReset);
        formCard.setBorder(BorderFactory.createTitledBorder("Form " + title));
        formCard.add(formScroll, BorderLayout.CENTER);
        formCard.add(buttons, BorderLayout.SOUTH);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                placeForm();
            }
        });
        placeForm();
        setEditMode(false);
    }

    /** Menempatkan form di kanan (layar lebar) atau di bawah (layar sempit). */
    private void placeForm() {
        boolean wide = getWidth() == 0 || getWidth() >= BREAKPOINT;
        if (placed && wide == formOnSide) {
            return;
        }
        remove(formCard);
        formCard.setPreferredSize(wide ? new Dimension(390, 10) : new Dimension(10, 270));
        add(formCard, wide ? BorderLayout.EAST : BorderLayout.SOUTH);
        formOnSide = wide;
        placed = true;
        revalidate();
        repaint();
    }

    // ------------------------------------------------------------------ API untuk Controller

    public void setTableModel(ListTableModel<T> model) {
        table.setModel(model);
        Theme.applyColumnWidths(table, model);
        lblJumlah.setText(model.getRowCount() + " data");
        model.addTableModelListener(e -> lblJumlah.setText(model.getRowCount() + " data"));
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

    public void addRefreshListener(ActionListener l) { btnRefresh.addActionListener(l); }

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
        btnRefresh.setEnabled(!busy);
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
