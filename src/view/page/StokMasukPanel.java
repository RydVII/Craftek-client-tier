package view.page;

import model.Barang;
import model.StokMasuk;
import model.Supplier;
import view.component.Combos;
import view.component.CrudPanel;
import view.component.DateField;
import view.component.FormPanel;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JTextField;

/** View sub-modul "Stok Masuk" (Menu Stok). */
public class StokMasukPanel extends CrudPanel<StokMasuk> {

    private final JTextField txtId = readOnlyField("(otomatis)");
    private final JComboBox<Supplier> cmbSupplier = new JComboBox<>();
    private final JComboBox<Barang> cmbBarang = new JComboBox<>();
    private final DateField txtTanggal = new DateField();
    private final JTextField txtJumlah = new JTextField();
    private final JTextField txtHargaBeli = new JTextField();

    public StokMasukPanel() {
        super("Stok Masuk", "Pembelian barang dari supplier (stok barang bertambah otomatis)");
        initUI();
    }

    @Override
    protected JComponent createFormContent() {
        FormPanel f = new FormPanel();
        f.addRow("ID Stok Masuk", txtId);
        f.addRow("Supplier *", cmbSupplier);
        f.addRow("Barang *", cmbBarang);
        f.addRow("Tanggal *", txtTanggal);
        f.addRow("Jumlah *", txtJumlah);
        f.addRow("Harga Beli (Rp) *", txtHargaBeli);
        return f.done();
    }

    @Override
    public void clearForm() {
        txtId.setText("(otomatis)");
        if (cmbSupplier.getItemCount() > 0) {
            cmbSupplier.setSelectedIndex(0);
        }
        if (cmbBarang.getItemCount() > 0) {
            cmbBarang.setSelectedIndex(0);
        }
        txtTanggal.setDate(LocalDate.now());
        txtJumlah.setText("1");
        txtHargaBeli.setText("");
    }

    @Override
    public void fillForm(StokMasuk s) {
        txtId.setText(s.getIdStokMasuk());
        Combos.selectById(cmbSupplier, s.getIdSupplier());
        Combos.selectById(cmbBarang, s.getIdBarang());
        txtTanggal.setDate(s.getTanggal());
        txtJumlah.setText(String.valueOf(s.getJumlah()));
        txtHargaBeli.setText(String.valueOf(s.getHargaBeli()));
    }

    public void setSupplierOptions(List<Supplier> items) { Combos.setOptions(cmbSupplier, items, false); }

    public void setBarangOptions(List<Barang> items) { Combos.setOptions(cmbBarang, items, false); }

    public Supplier getSupplier() { return Combos.selected(cmbSupplier); }

    public Barang getBarang() { return Combos.selected(cmbBarang); }

    public String getTanggal() { return txtTanggal.getText(); }

    public String getJumlah() { return txtJumlah.getText(); }

    public String getHargaBeli() { return txtHargaBeli.getText(); }
}
