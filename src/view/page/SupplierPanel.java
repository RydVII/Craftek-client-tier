package view.page;

import model.Supplier;
import view.component.CrudPanel;
import view.component.FormPanel;
import javax.swing.JComponent;
import javax.swing.JTextField;

/** View sub-modul "Supplier" (Menu Stok). */
public class SupplierPanel extends CrudPanel<Supplier> {

    private final JTextField txtId = readOnlyField("(otomatis)");
    private final JTextField txtNama = new JTextField();
    private final JTextField txtNoHp = new JTextField();
    private final JTextField txtAlamat = new JTextField();

    public SupplierPanel() {
        super("Data Supplier", "Pemasok barang dan sparepart");
        initUI();
    }

    @Override
    protected JComponent createFormContent() {
        FormPanel f = new FormPanel();
        f.addRow("ID Supplier", txtId);
        f.addRow("Nama Supplier *", txtNama);
        f.addRow("No. HP", txtNoHp);
        f.addRow("Alamat", txtAlamat);
        return f.done();
    }

    @Override
    public void clearForm() {
        txtId.setText("(otomatis)");
        txtNama.setText("");
        txtNoHp.setText("");
        txtAlamat.setText("");
    }

    @Override
    public void fillForm(Supplier s) {
        txtId.setText(s.getIdSupplier());
        txtNama.setText(s.getNamaSupplier());
        txtNoHp.setText(s.getNoHp() == null ? "" : s.getNoHp());
        txtAlamat.setText(s.getAlamat() == null ? "" : s.getAlamat());
    }

    public String getNama() { return txtNama.getText(); }

    public String getNoHp() { return txtNoHp.getText(); }

    public String getAlamat() { return txtAlamat.getText(); }
}
