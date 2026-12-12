package view.page;

import model.Perangkat;
import model.Servis;
import model.StatusServis;
import model.Teknisi;
import util.Format;
import view.component.Combos;
import view.component.CrudPanel;
import view.component.DateField;
import view.component.FormPanel;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JTextField;

/** View sub-modul "Pendaftaran" servis (Menu Servis). Status & tanggal selesai hanya ditampilkan. */
public class PendaftaranServisPanel extends CrudPanel<Servis> {

    private final JTextField txtId = readOnlyField("(otomatis)");
    private final JComboBox<Perangkat> cmbPerangkat = new JComboBox<>();
    private final JComboBox<Teknisi> cmbTeknisi = new JComboBox<>();
    private final DateField txtTanggalMasuk = new DateField();
    private final JTextField txtTanggalSelesai = readOnlyField("-");
    private final JTextField txtKeluhan = new JTextField();
    private final JTextField txtStatus = readOnlyField(StatusServis.MENUNGGU.getLabel());

    public PendaftaranServisPanel() {
        super("Pendaftaran Servis", "Terima perangkat pelanggan dan tentukan teknisi");
        initUI();
    }

    @Override
    protected JComponent createFormContent() {
        FormPanel f = new FormPanel();
        f.addRow("ID Servis", txtId);
        f.addRow("Perangkat *", cmbPerangkat);
        f.addRow("Teknisi *", cmbTeknisi);
        f.addRow("Tanggal Masuk *", txtTanggalMasuk);
        f.addRow("Tanggal Selesai", txtTanggalSelesai);
        f.addRow("Keluhan *", txtKeluhan);
        f.addRow("Status", txtStatus);
        return f.done();
    }

    @Override
    public void clearForm() {
        txtId.setText("(otomatis)");
        if (cmbPerangkat.getItemCount() > 0) {
            cmbPerangkat.setSelectedIndex(0);
        }
        if (cmbTeknisi.getItemCount() > 0) {
            cmbTeknisi.setSelectedIndex(0);
        }
        txtTanggalMasuk.setDate(LocalDate.now());
        txtTanggalSelesai.setText("-");
        txtKeluhan.setText("");
        txtStatus.setText(StatusServis.MENUNGGU.getLabel());
    }

    @Override
    public void fillForm(Servis s) {
        txtId.setText(s.getIdServis());
        Combos.selectById(cmbPerangkat, s.getIdPerangkat());
        Combos.selectById(cmbTeknisi, s.getIdTeknisi());
        txtTanggalMasuk.setDate(s.getTanggalMasuk());
        txtTanggalSelesai.setText(Format.date(s.getTanggalSelesai()));
        txtKeluhan.setText(s.getKeluhan() == null ? "" : s.getKeluhan());
        txtStatus.setText(s.getStatus().getLabel());
    }

    public void setPerangkatOptions(List<Perangkat> items) { Combos.setOptions(cmbPerangkat, items, false); }

    public void setTeknisiOptions(List<Teknisi> items) { Combos.setOptions(cmbTeknisi, items, false); }

    public Perangkat getPerangkat() { return Combos.selected(cmbPerangkat); }

    public Teknisi getTeknisi() { return Combos.selected(cmbTeknisi); }

    public String getTanggalMasuk() { return txtTanggalMasuk.getText(); }

    public String getKeluhan() { return txtKeluhan.getText(); }
}
