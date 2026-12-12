package view.page;

import view.Page;
import view.Theme;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import net.miginfocom.swing.MigLayout;

/**
 * Halaman Beranda: 6 kartu menu. Jumlah kolom kartu menyesuaikan lebar jendela
 * (3 / 2 / 1 kolom) -> contoh UI responsif.
 */
public class DashboardPanel extends JPanel {

    private static final Map<String, String> DESKRIPSI = Map.of(
            "Data Pelanggan", "Pelanggan dan perangkat yang diservis.",
            "Layanan", "Daftar layanan, biaya jasa, dan garansi.",
            "Stok", "Barang, stok masuk, dan supplier.",
            "Servis", "Pendaftaran, proses servis, dan teknisi.",
            "Pembayaran", "Pembayaran servis dan penjualan barang.",
            "Laporan Riwayat", "Riwayat servis, penjualan, dan stok.");

    private final JPanel grid = new WidthTrackingPanel(layoutFor(3));
    private int columns = 3;

    public DashboardPanel(Consumer<Page> onOpen) {
        super(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel title = new JLabel("Craftek Computer");
        title.setFont(Theme.TITLE.deriveFont(26f));
        title.setForeground(Theme.PRIMARY);
        JLabel sub = new JLabel("Sistem Manajemen Servis Laptop / Counter  -  pilih menu untuk memulai");
        sub.setForeground(Theme.MUTED);
        JPanel head = new JPanel(new BorderLayout());
        head.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        head.add(title, BorderLayout.NORTH);
        head.add(sub, BorderLayout.SOUTH);
        add(head, BorderLayout.NORTH);

        int no = 1;
        for (String group : Page.groups()) {
            grid.add(card(no++, group, onOpen));
        }
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.add(grid, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(wrap);
        scroll.setBorder(null);
        add(scroll, BorderLayout.CENTER);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int w = getWidth();
                int cols = w >= 1000 ? 3 : (w >= 640 ? 2 : 1);
                if (cols != columns) {
                    columns = cols;
                    grid.setLayout(layoutFor(cols));
                    grid.revalidate();
                }
            }
        });
    }

    /** Panel yang lebarnya selalu mengikuti viewport JScrollPane (tidak muncul scrollbar horizontal). */
    private static final class WidthTrackingPanel extends JPanel implements Scrollable {
        WidthTrackingPanel(java.awt.LayoutManager layout) {
            super(layout);
        }

        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }

        @Override public int getScrollableUnitIncrement(Rectangle r, int orientation, int direction) { return 16; }

        @Override public int getScrollableBlockIncrement(Rectangle r, int orientation, int direction) { return 64; }

        @Override public boolean getScrollableTracksViewportWidth() { return true; }

        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    /** MigLayout dengan N kolom sama lebar; jumlah kolom berubah mengikuti lebar jendela. */
    private static MigLayout layoutFor(int cols) {
        return new MigLayout("insets 0, fillx, wrap " + cols + ", gap 14", "[grow,fill,sizegroup col]", "[fill,sizegroup row]");
    }

    private JPanel card(int no, String group, Consumer<Page> onOpen) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.PRIMARY, 1, true),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        JLabel name = new JLabel(no + ". " + group);
        name.setFont(name.getFont().deriveFont(Font.BOLD, 16f));
        name.setForeground(Theme.PRIMARY);
        JLabel desc = new JLabel("<html>" + DESKRIPSI.get(group) + "</html>");
        desc.setForeground(Theme.MUTED);
        JPanel top = new JPanel(new BorderLayout(0, 4));
        top.setOpaque(false);
        top.add(name, BorderLayout.NORTH);
        top.add(desc, BorderLayout.CENTER);

        // tombol sub-menu: grid 2 kolom agar kartu dapat menyusut mengikuti lebar jendela
        JPanel buttons = new JPanel(new MigLayout("insets 0, wrap 2, gap 6", "[grow,fill,sizegroup btn][grow,fill,sizegroup btn]"));
        buttons.setOpaque(false);
        List<Page> pages = Page.inGroup(group);
        for (Page p : pages) {
            JButton b = new JButton(p.getTitle());
            b.addActionListener(e -> onOpen.accept(p));
            buttons.add(b);
        }
        card.add(top, BorderLayout.NORTH);
        card.add(buttons, BorderLayout.CENTER);
        return card;
    }
}
