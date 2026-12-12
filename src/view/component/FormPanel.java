package view.component;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import net.miginfocom.swing.MigLayout;

/**
 * Panel form dua kolom (label - isian) berbasis MigLayout (lib/miglayout-*.jar).
 * Isian melebar mengikuti lebar panel.
 */
public class FormPanel extends JPanel {

    public FormPanel() {
        super(new MigLayout("insets 10, fillx, wrap 2, gapy 10", "[]14[grow,fill]"));
    }

    public void addRow(String label, JComponent field) {
        add(new JLabel(label), "aligny top, gaptop 4");
        add(field, "growx");
    }

    /** Pengisi ruang di bawah baris terakhir agar isian tetap rapat ke atas. */
    public FormPanel done() {
        add(new JPanel(), "span 2, grow, push");
        return this;
    }
}
