package view.page;

import model.ReportTable;
import model.table.ReportTableModel;
import util.BusyAware;
import view.Theme;
import view.component.ColorButton;
import view.component.DateField;
import view.component.Dialogs;
import view.component.PageHeader;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.io.File;
import java.time.LocalDate;
import javax.swing.JFileChooser;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

/** Satu tab laporan: filter rentang tanggal, tabel hasil, dan ringkasan. Dipakai ulang untuk 4 laporan. */
public class ReportTabPanel extends JPanel implements BusyAware {

    private final PageHeader header;
    private final DateField txtDari = new DateField();
    private final DateField txtSampai = new DateField();
    private final JButton btnTampil = ColorButton.of("Tampilkan");
    private final JButton btnCsv = ColorButton.of("Ekspor CSV");
    private final JTable table = new JTable();
    private final ReportTableModel model = new ReportTableModel();
    private final JLabel lblSummary = new JLabel(" ");

    public ReportTabPanel(String title, String subtitle) {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        header = new PageHeader(title, subtitle);
        txtDari.setDate(LocalDate.now().minusDays(30));
        txtSampai.setDate(LocalDate.now());
        txtDari.setColumns(9);
        txtSampai.setColumns(9);
        table.setModel(model);
        Theme.styleTable(table);
        btnCsv.setEnabled(false);

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        filter.add(new JLabel("Dari:"));
        filter.add(txtDari);
        filter.add(new JLabel("Sampai:"));
        filter.add(txtSampai);
        filter.add(btnTampil);
        filter.add(btnCsv);
        JPanel north = new JPanel(new BorderLayout());
        north.add(header, BorderLayout.NORTH);
        north.add(filter, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        lblSummary.setFont(lblSummary.getFont().deriveFont(Font.BOLD, 13f));
        lblSummary.setForeground(Theme.PRIMARY);
        add(lblSummary, BorderLayout.SOUTH);
    }

    public String getDari() { return txtDari.getText(); }

    public String getSampai() { return txtSampai.getText(); }

    public ReportTableModel getTableModel() { return model; }

    public void showReport(ReportTable report) {
        model.setReport(report);
        lblSummary.setText(report.getSummary());
        btnCsv.setEnabled(model.getRowCount() > 0);
    }

    public void addTampilListener(ActionListener l) { btnTampil.addActionListener(l); }

    public void addCsvListener(ActionListener l) { btnCsv.addActionListener(l); }

    @Override
    public void setBusy(boolean busy) {
        header.setBusy(busy);
        btnTampil.setEnabled(!busy);
        setCursor(busy ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : Cursor.getDefaultCursor());
    }

    /** @return berkas tujuan ekspor CSV, atau null bila dibatalkan. */
    public File chooseCsvFile(String defaultName) {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(defaultName));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File f = fc.getSelectedFile();
        return f.getName().toLowerCase().endsWith(".csv") ? f : new File(f.getPath() + ".csv");
    }

    public void showWarning(String m) { Dialogs.warning(this, m); }

    public void showError(String m) { Dialogs.error(this, m); }

    public void showInfo(String m) { Dialogs.info(this, m); }
}
