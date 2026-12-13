package view.component;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import net.miginfocom.swing.MigLayout;
import view.Theme;

/**
 * Judul halaman + (opsional) tab sub-modul + indikator loading (aktif saat SwingWorker berjalan).
 * Subtitle ditampilkan sebagai tooltip pada judul.
 */
public class PageHeader extends JPanel {

    private final JLabel lblTitle;
    private final JProgressBar progress = new JProgressBar();
    private final JPanel tabsHolder = new JPanel(new java.awt.BorderLayout());

    public PageHeader(String title, String subtitle) {
        super(new MigLayout("insets 0 0 8 0, fillx, wrap 2", "[grow][]", "[]6[]"));
        lblTitle = new JLabel(title);
        lblTitle.setFont(Theme.TITLE);
        lblTitle.setForeground(Theme.PRIMARY);
        lblTitle.setToolTipText(subtitle);

        progress.setIndeterminate(true);
        progress.setVisible(false);
        tabsHolder.setOpaque(false);

        add(lblTitle, "growx");
        add(progress, "w 130!, h 8!, aligny center");
        add(tabsHolder, "span 2, growx");
    }

    /** Memasang tab sub-modul di bawah judul; judul halaman menjadi nama menu utamanya. */
    public void setTabs(PageTabs tabs) {
        lblTitle.setText(tabs.getGroup());
        tabsHolder.removeAll();
        tabsHolder.add(tabs, java.awt.BorderLayout.WEST);
        revalidate();
        repaint();
    }

    public void setBusy(boolean busy) {
        progress.setVisible(busy);
    }
}
