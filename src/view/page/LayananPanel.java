package view.page;

import model.Layanan;
import view.component.CrudPanel;
import view.component.FormPanel;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JTextField;

/** View menu "Layanan" (Daftar Layanan). */
public class LayananPanel extends CrudPanel<Layanan> {

    private final JTextField txtId = readOnlyField("(otomatis)");
    private final JTextField txtNama = new JTextField();
    private final JComboBox<String> cmbKategori = new JComboBox<>(
            new String[]{"Software", "Hardware", "Upgrade", "Maintenance"});
    private final JTextField txtBiaya = new JTextField();
    private final JTextField txtGaransi = new JTextField();

    public LayananPanel() {
        super("Daftar Layanan", "Jenis layanan servis beserta biaya jasa dan garansi");
        cmbKategori.setEditable(true);
        initUI();
    }

    @Override
    protected JComponent createFormContent() {
        FormPanel f = new FormPanel();
        f.addRow("ID Layanan", txtId);
        f.addRow("Nama Layanan *", txtNama);
        f.addRow("Kategori", cmbKategori);
        f.addRow("Biaya Jasa (Rp) *", txtBiaya);
        f.addRow("Garansi (hari)", txtGaransi);
        return f.done();
    }

    @Override
    public void clearForm() {
        txtId.setText("(otomatis)");
        txtNama.setText("");
        cmbKategori.setSelectedIndex(0);
        txtBiaya.setText("");
        txtGaransi.setText("0");
    }

    @Override
    public void fillForm(Layanan l) {
        txtId.setText(l.getIdLayanan());
        txtNama.setText(l.getNamaLayanan());
        cmbKategori.setSelectedItem(l.getKategori());
        txtBiaya.setText(String.valueOf(l.getBiayaJasa()));
        txtGaransi.setText(String.valueOf(l.getGaransiHari()));
    }

    public String getNama() { return txtNama.getText(); }

    public String getKategori() { return cmbKategori.getSelectedItem() == null ? "" : cmbKategori.getSelectedItem().toString(); }

    public String getBiaya() { return txtBiaya.getText(); }

    public String getGaransi() { return txtGaransi.getText(); }
}
