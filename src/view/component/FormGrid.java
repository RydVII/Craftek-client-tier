package view.component;

import java.awt.Font;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import net.miginfocom.swing.MigLayout;

/**
 * Isi form dua kolom dengan label di atas isian (sesuai mockup). {@link #addRow} mengisi satu
 * kolom, {@link #addWide} membentang dua kolom (mis. Alamat).
 */
public class FormGrid extends JPanel {

    public FormGrid() {
        super(new MigLayout("insets 0, wrap 2, gapx 18, gapy 8", "[200:260:340,fill][200:260:340,fill]"));
        setOpaque(false);
    }

    public void addRow(String label, JComponent field) {
        add(cell(label, field));
    }

    public void addWide(String label, JComponent field) {
        add(cell(label, field), "span 2, growx");
    }

    /** Untuk menjaga gaya pemanggilan yang sama dengan FormPanel. */
    public FormGrid done() {
        return this;
    }

    private static JPanel cell(String label, JComponent field) {
        JPanel p = new JPanel(new MigLayout("insets 0, wrap 1, gapy 2, fillx", "[grow,fill]"));
        p.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 12f));
        p.add(l);
        p.add(field);
        return p;
    }
}
