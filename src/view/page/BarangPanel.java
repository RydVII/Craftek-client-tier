package view.page;

import model.Barang;
import model.KategoriBarang;
import model.table.BarangTableModel;
import view.Theme;
import view.component.CrudPanel;
import view.component.FormPanel;
import java.awt.Color;
import java.awt.Component;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.table.TableCellRenderer;

/** View sub-modul "Barang" (Menu Stok). Baris dengan stok menipis diberi warna merah muda. */
public class BarangPanel extends CrudPanel<Barang> {

    private final JTextField txtId = readOnlyField("(otomatis)");
    private final JTextField txtNama = new JTextField();
    private final JComboBox<KategoriBarang> cmbKategori = new JComboBox<>(KategoriBarang.values());
    private final JTextField txtHarga = new JTextField();
    private final JTextField txtStok = new JTextField();
    private final JTextField txtStokMin = new JTextField();

    public BarangPanel() {
        super("Data Barang", "Laptop, sparepart, dan aksesoris (baris merah muda = stok menipis)");
        initUI();
    }

    @Override
    protected JTable createTable() {
        return new JTable() {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                if (!isRowSelected(row)) {
                    boolean menipis = getModel() instanceof BarangTableModel
                            && ((BarangTableModel) getModel()).isStokMenipis(convertRowIndexToModel(row));
                    // renderer dipakai ulang antar sel, jadi warna harus selalu diatur eksplisit
                    Color alt = UIManager.getColor("Table.alternateRowColor");
                    Color normal = (row % 2 == 1 && alt != null) ? alt : getBackground();
                    c.setBackground(menipis ? Theme.DANGER_BG : normal);
                }
                return c;
            }
        };
    }

    @Override
    protected JComponent createFormContent() {
        FormPanel f = new FormPanel();
        f.addRow("ID Barang", txtId);
        f.addRow("Nama Barang *", txtNama);
        f.addRow("Kategori *", cmbKategori);
        f.addRow("Harga (Rp) *", txtHarga);
        f.addRow("Stok *", txtStok);
        f.addRow("Stok Minimum *", txtStokMin);
        return f.done();
    }

    @Override
    public void clearForm() {
        txtId.setText("(otomatis)");
        txtNama.setText("");
        cmbKategori.setSelectedItem(KategoriBarang.SPAREPART);
        txtHarga.setText("");
        txtStok.setText("0");
        txtStokMin.setText("0");
    }

    @Override
    public void fillForm(Barang b) {
        txtId.setText(b.getIdBarang());
        txtNama.setText(b.getNamaBarang());
        cmbKategori.setSelectedItem(b.getKategori());
        txtHarga.setText(String.valueOf(b.getHarga()));
        txtStok.setText(String.valueOf(b.getStok()));
        txtStokMin.setText(String.valueOf(b.getStokMinimum()));
    }

    public String getNama() { return txtNama.getText(); }

    public KategoriBarang getKategori() { return (KategoriBarang) cmbKategori.getSelectedItem(); }

    public String getHarga() { return txtHarga.getText(); }

    public String getStok() { return txtStok.getText(); }

    public String getStokMinimum() { return txtStokMin.getText(); }
}
