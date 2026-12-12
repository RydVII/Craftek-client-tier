package view.page;

import model.Pelanggan;
import model.Perangkat;
import view.component.Combos;
import view.component.CrudPanel;
import view.component.FormPanel;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JTextField;

/** View sub-modul "Perangkat" (Menu Data Pelanggan). */
public class PerangkatPanel extends CrudPanel<Perangkat> {

    private final JTextField txtId = readOnlyField("(otomatis)");
    private final JComboBox<Pelanggan> cmbPelanggan = new JComboBox<>();
    private final JTextField txtMerk = new JTextField();
    private final JTextField txtTipe = new JTextField();
    private final JTextField txtSerial = new JTextField();
    private final JTextField txtTahun = new JTextField();

    public PerangkatPanel() {
        super("Data Perangkat", "Laptop / perangkat milik pelanggan");
        initUI();
    }

    @Override
    protected JComponent createFormContent() {
        FormPanel f = new FormPanel();
        f.addRow("ID Perangkat", txtId);
        f.addRow("Pelanggan *", cmbPelanggan);
        f.addRow("Merk *", txtMerk);
        f.addRow("Tipe *", txtTipe);
        f.addRow("Serial Number *", txtSerial);
        f.addRow("Tahun", txtTahun);
        return f.done();
    }

    @Override
    public void clearForm() {
        txtId.setText("(otomatis)");
        if (cmbPelanggan.getItemCount() > 0) {
            cmbPelanggan.setSelectedIndex(0);
        }
        txtMerk.setText("");
        txtTipe.setText("");
        txtSerial.setText("");
        txtTahun.setText("");
    }

    @Override
    public void fillForm(Perangkat p) {
        txtId.setText(p.getIdPerangkat());
        Combos.selectById(cmbPelanggan, p.getIdPelanggan());
        txtMerk.setText(p.getMerk());
        txtTipe.setText(p.getTipe());
        txtSerial.setText(p.getSerialNumber());
        txtTahun.setText(p.getTahun() == null ? "" : String.valueOf(p.getTahun()));
    }

    public void setPelangganOptions(List<Pelanggan> items) { Combos.setOptions(cmbPelanggan, items, false); }

    public Pelanggan getPelanggan() { return Combos.selected(cmbPelanggan); }

    public String getMerk() { return txtMerk.getText(); }

    public String getTipe() { return txtTipe.getText(); }

    public String getSerial() { return txtSerial.getText(); }

    public String getTahun() { return txtTahun.getText(); }
}
