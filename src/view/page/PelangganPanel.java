package view.page;

import model.Pelanggan;
import view.component.CrudPanel;
import view.component.FormGrid;
import javax.swing.JComponent;
import javax.swing.JTextField;

/** View sub-modul "Pelanggan" (Menu Data Pelanggan). */
public class PelangganPanel extends CrudPanel<Pelanggan> {

    private final JTextField txtNama = new JTextField();
    private final JTextField txtNoHp = new JTextField();
    private final JTextField txtAlamat = new JTextField();

    public PelangganPanel() {
        super("Data Pelanggan", "Kelola data pelanggan counter");
        initUI();
    }

    @Override
    protected JComponent createFormContent() {
        FormGrid f = new FormGrid();
        f.addRow("Nama *", txtNama);
        f.addRow("No. HP", txtNoHp);
        f.addWide("Alamat", txtAlamat);
        return f.done();
    }

    @Override
    public void clearForm() {
        txtNama.setText("");
        txtNoHp.setText("");
        txtAlamat.setText("");
        txtNama.requestFocusInWindow();
    }

    @Override
    public void fillForm(Pelanggan p) {
        txtNama.setText(p.getNama());
        txtNoHp.setText(p.getNoHp() == null ? "" : p.getNoHp());
        txtAlamat.setText(p.getAlamat() == null ? "" : p.getAlamat());
    }

    public String getNama() { return txtNama.getText(); }

    public String getNoHp() { return txtNoHp.getText(); }

    public String getAlamat() { return txtAlamat.getText(); }
}
