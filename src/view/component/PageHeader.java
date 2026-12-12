package view.component;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import net.miginfocom.swing.MigLayout;
import view.Theme;

/** Judul halaman + indikator loading (aktif saat SwingWorker berjalan). */
public class PageHeader extends JPanel {

    private final JProgressBar progress = new JProgressBar();

    public PageHeader(String title, String subtitle) {
        super(new MigLayout("insets 0 0 6 0, fillx", "[grow][]", "[]"));
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(Theme.TITLE);
        lblTitle.setForeground(Theme.PRIMARY);
        JLabel lblSub = new JLabel(subtitle);
        lblSub.setFont(Theme.SUBTITLE);
        lblSub.setForeground(Theme.MUTED);

        JPanel text = new JPanel(new MigLayout("insets 0, wrap 1, gapy 0", "[grow]"));
        text.setOpaque(false);
        text.add(lblTitle);
        text.add(lblSub);

        progress.setIndeterminate(true);
        progress.setVisible(false);
        add(text, "growx");
        add(progress, "w 130!, h 8!, aligny center");
    }

    public void setBusy(boolean busy) {
        progress.setVisible(busy);
    }
}
