package view.page;

import model.DashboardStats;
import util.Format;
import view.Page;
import view.Theme;
import view.component.RoundedPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import net.miginfocom.swing.MigLayout;

/**
 * Halaman Beranda: sambutan, 4 kartu statistik, dan kartu "Menu utama" (klik untuk membuka modul).
 * Jumlah kolom kartu menyesuaikan lebar jendela (UI responsif).
 */
public class DashboardPanel extends JPanel {

    private static final Map<String, String> DESKRIPSI = Map.of(
            "Data Pelanggan", "Pelanggan dan perangkat yang diservis.",
            "Layanan", "Daftar layanan, biaya jasa, dan garansi.",
            "Stok", "Barang, stok masuk, dan supplier.",
            "Servis", "Pendaftaran, proses servis, dan teknisi.",
            "Pembayaran", "Pembayaran servis dan penjualan barang.",
            "Laporan Riwayat", "Riwayat servis, penjualan, dan stok.");

    private final JLabel lblServis = valueLabel();
    private final JLabel lblDikerjakan = valueLabel();
    private final JLabel lblStok = valueLabel();
    private final JLabel lblPendapatan = valueLabel();

    private final JPanel statsGrid = new WidthTrackingPanel(gridLayout(4));
    private final JPanel menuGrid = new WidthTrackingPanel(gridLayout(3));
    private int statCols = 4;
    private int menuCols = 3;

    public DashboardPanel(Consumer<Page> onOpen) {
        super(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JPanel content = new WidthTrackingPanel(new MigLayout("insets 0, fillx, wrap 1, gapy 8", "[grow,fill]"));

        JLabel title = new JLabel("Dashboard");
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.PRIMARY);
        JLabel welcome = new JLabel("Selamat datang di Aplikasi Manajemen Counter Laptop Craftek Computer");
        welcome.setForeground(new Color(0x374151));
        content.add(title);
        content.add(welcome, "gapbottom 6");

        statsGrid.add(statCard("Servis hari ini", lblServis));
        statsGrid.add(statCard("Sedang dikerjakan", lblDikerjakan));
        statsGrid.add(statCard("Stok menipis", lblStok));
        statsGrid.add(statCard("Pendapatan hari ini", lblPendapatan));
        content.add(statsGrid);

        JLabel menu = new JLabel("Menu utama");
        menu.setFont(menu.getFont().deriveFont(Font.BOLD, 14f));
        content.add(menu, "gaptop 10");

        for (String group : Page.groups()) {
            menuGrid.add(menuCard(group, () -> onOpen.accept(Page.first(group))));
        }
        content.add(menuGrid);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.add(content, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(wrap);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        setStatsPlaceholder();

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int w = getWidth();
                int sc = w >= 900 ? 4 : (w >= 560 ? 2 : 1);
                int mc = w >= 900 ? 3 : (w >= 560 ? 2 : 1);
                if (sc != statCols) {
                    statCols = sc;
                    statsGrid.setLayout(gridLayout(sc));
                    statsGrid.revalidate();
                }
                if (mc != menuCols) {
                    menuCols = mc;
                    menuGrid.setLayout(gridLayout(mc));
                    menuGrid.revalidate();
                }
            }
        });
    }

    // ------------------------------------------------------------------ API untuk Controller

    public void setStats(DashboardStats s) {
        lblServis.setText(String.valueOf(s.servisHariIni()));
        lblDikerjakan.setText(String.valueOf(s.sedangDikerjakan()));
        lblStok.setText(String.valueOf(s.stokMenipis()));
        lblPendapatan.setText(Format.rupiah(s.pendapatanHariIni()));
    }

    public void setStatsPlaceholder() {
        lblServis.setText("-");
        lblDikerjakan.setText("-");
        lblStok.setText("-");
        lblPendapatan.setText("-");
    }

    // ------------------------------------------------------------------ komponen

    private static JLabel valueLabel() {
        JLabel l = new JLabel("-");
        l.setFont(l.getFont().deriveFont(Font.BOLD, 22f));
        l.setForeground(Theme.PRIMARY);
        return l;
    }

    private static JComponent statCard(String label, JLabel value) {
        RoundedPanel card = new RoundedPanel(new MigLayout("insets 10 14 10 14, wrap 1, gapy 2", "[grow,fill]"),
                Theme.CARD_BLUE, new Color(0xC9D6E6), 10);
        JLabel l = new JLabel(label);
        l.setForeground(new Color(0x374151));
        l.setFont(l.getFont().deriveFont(12f));
        card.add(l);
        card.add(value);
        return card;
    }

    private static JComponent menuCard(String group, Runnable onClick) {
        RoundedPanel card = new RoundedPanel(new MigLayout("insets 12 14 12 14, wrap 1, gapy 3", "[grow,fill]"),
                Color.WHITE, Theme.PRIMARY, 8);
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JLabel name = new JLabel(group);
        name.setFont(name.getFont().deriveFont(Font.BOLD, 14f));
        name.setForeground(Theme.PRIMARY);
        JLabel desc = new JLabel("<html>" + DESKRIPSI.get(group) + "</html>");
        desc.setForeground(Theme.MUTED);
        desc.setFont(desc.getFont().deriveFont(11.5f));
        card.add(name);
        card.add(desc);

        MouseAdapter click = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                onClick.run();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                card.setFill(new Color(0xF1F6FC));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setFill(Color.WHITE);
            }
        };
        card.addMouseListener(click);
        name.addMouseListener(click);
        desc.addMouseListener(click);
        return card;
    }

    /** MigLayout dengan N kolom sama lebar; jumlah kolom berubah mengikuti lebar jendela. */
    private static MigLayout gridLayout(int cols) {
        return new MigLayout("insets 0, fillx, wrap " + cols + ", gap 12", "[grow,fill,sizegroup col]", "[fill,sizegroup row]");
    }

    /** Panel yang lebarnya selalu mengikuti viewport JScrollPane (tidak muncul scrollbar horizontal). */
    private static final class WidthTrackingPanel extends JPanel implements Scrollable {
        WidthTrackingPanel(LayoutManager layout) {
            super(layout);
        }

        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }

        @Override public int getScrollableUnitIncrement(Rectangle r, int orientation, int direction) { return 16; }

        @Override public int getScrollableBlockIncrement(Rectangle r, int orientation, int direction) { return 64; }

        @Override public boolean getScrollableTracksViewportWidth() { return true; }

        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }
}
