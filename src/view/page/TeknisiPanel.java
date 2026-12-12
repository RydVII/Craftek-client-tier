package view.page;

import model.Teknisi;
import view.component.CrudPanel;
import view.component.FormPanel;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JTextField;

/** View sub-modul "Teknisi" (Menu Servis). */
public class TeknisiPanel extends CrudPanel<Teknisi> {

    private final JTextField txtId = readOnlyField("(otomatis)");
    private final JTextField txtNama = new JTextField();
    private final JTextField txtNoHp = new JTextField();
    private final JComboBox<String> cmbSpesialisasi = new JComboBox<>(
            new String[]{"Hardware", "Software", "Hardware & Upgrade", "Software & Data Recovery"});

    public TeknisiPanel() {
        super("Data Teknisi", "Teknisi yang menangani servis");
        cmbSpesialisasi.setEditable(true);
        initUI();
    }

    @Override
    protected JComponent createFormContent() {
        FormPanel f = new FormPanel();
        f.addRow("ID Teknisi", txtId);
        f.addRow("Nama *", txtNama);
        f.addRow("No. HP", txtNoHp);
        f.addRow("Spesialisasi", cmbSpesialisasi);
        return f.done();
    }

    @Override
    public void clearForm() {
        txtId.setText("(otomatis)");
        txtNama.setText("");
        txtNoHp.setText("");
        cmbSpesialisasi.setSelectedIndex(0);
    }

    @Override
    public void fillForm(Teknisi t) {
        txtId.setText(t.getIdTeknisi());
        txtNama.setText(t.getNama());
        txtNoHp.setText(t.getNoHp() == null ? "" : t.getNoHp());
        cmbSpesialisasi.setSelectedItem(t.getSpesialisasi());
    }

    public String getNama() { return txtNama.getText(); }

    public String getNoHp() { return txtNoHp.getText(); }

    public String getSpesialisasi() {
        return cmbSpesialisasi.getSelectedItem() == null ? "" : cmbSpesialisasi.getSelectedItem().toString();
    }
}
