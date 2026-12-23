package view;

import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame extends JFrame {
    private static final int COMPACT_BREAKPOINT = 820;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final JPanel navPanel = new JPanel();
    private final JLabel lblRealtime = new JLabel("Realtime: Offline");

    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private String activeMenu = "PEMBAYARAN";

    // Modul Pembayaran (dengan 2 tab sesuai mockup: Pembayaran Servis & Penjualan Barang)
    private final PembayaranServisPanel pembayaranServisPanel = new PembayaranServisPanel();
    private final PenjualanPanel penjualanPanel = new PenjualanPanel();
    private final JPanel pembayaranContainer = new JPanel(new MigLayout("fill, insets 20 24 16 24", "[grow]", "[][][grow]"));
    private final CardLayout pembayaranTabsLayout = new CardLayout();
    private final JPanel pembayaranTabsContent = new JPanel(pembayaranTabsLayout);
    private final JButton tabPembayaranServis = new JButton("Pembayaran Servis");
    private final JButton tabPenjualanBarang = new JButton("Penjualan Barang");

    // Modul Laporan Riwayat
    private final LaporanPanel laporanPanel = new LaporanPanel();

    private boolean isCompact = false;

    public MainFrame() {
        setTitle("Aplikasi Manajemen Counter Laptop — Craftek Computer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(680, 520));
        setSize(1120, 700);
        setLocationRelativeTo(null);

        contentPanel.setBackground(Color.WHITE);
        buildPembayaranContainer();

        // 6 Menu Sidebar sesuai mockup (4 menu lain dikosongkan dulu)
        contentPanel.add(createEmptyPlaceholder("Data Pelanggan"), "PELANGGAN");
        contentPanel.add(createEmptyPlaceholder("Layanan"), "LAYANAN");
        contentPanel.add(createEmptyPlaceholder("Stok"), "STOK");
        contentPanel.add(createEmptyPlaceholder("Servis"), "SERVIS");
        contentPanel.add(pembayaranContainer, "PEMBAYARAN");
        contentPanel.add(laporanPanel, "LAPORAN");

        addNavButton("PELANGGAN", "Data Pelanggan");
        addNavButton("LAYANAN", "Layanan");
        addNavButton("STOK", "Stok");
        addNavButton("SERVIS", "Servis");
        addNavButton("PEMBAYARAN", "Pembayaran");
        addNavButton("LAPORAN", "Laporan Riwayat");

        applyResponsiveLayout(false);
        selectMenu("PEMBAYARAN");

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                boolean shouldBeCompact = getWidth() < COMPACT_BREAKPOINT;
                if (shouldBeCompact != isCompact) {
                    applyResponsiveLayout(shouldBeCompact);
                }
            }
        });
    }

    private void buildPembayaranContainer() {
        pembayaranContainer.setBackground(Color.WHITE);
        JLabel title = new JLabel("Pembayaran");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        title.setForeground(new Color(0x0F, 0x17, 0x2A));
        pembayaranContainer.add(title, "wrap");

        JPanel tabBar = new JPanel(new MigLayout("insets 0, gap 6", "[][]", "[]"));
        tabBar.setOpaque(false);
        tabBar.add(tabPembayaranServis);
        tabBar.add(tabPenjualanBarang);
        pembayaranContainer.add(tabBar, "gaptop 4, gapbottom 10, wrap");

        pembayaranTabsContent.setOpaque(false);
        pembayaranTabsContent.add(pembayaranServisPanel, "SERVIS");
        pembayaranTabsContent.add(penjualanPanel, "PENJUALAN");
        pembayaranContainer.add(pembayaranTabsContent, "grow");

        tabPembayaranServis.addActionListener(e -> selectPembayaranTab("SERVIS"));
        tabPenjualanBarang.addActionListener(e -> selectPembayaranTab("PENJUALAN"));
        selectPembayaranTab("SERVIS");
    }

    private void selectPembayaranTab(String key) {
        pembayaranTabsLayout.show(pembayaranTabsContent, key);
        UiTheme.styleTabButton(tabPembayaranServis, "SERVIS".equals(key));
        UiTheme.styleTabButton(tabPenjualanBarang, "PENJUALAN".equals(key));
    }

    private JPanel createEmptyPlaceholder(String menuTitle) {
        JPanel p = new JPanel(new MigLayout("fill, insets 20 24 16 24", "[grow]", "[][grow]"));
        p.setBackground(Color.WHITE);
        JLabel title = new JLabel(menuTitle);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        title.setForeground(new Color(0x0F, 0x17, 0x2A));
        p.add(title, "wrap");
        JLabel note = new JLabel("Modul " + menuTitle + " belum diimplementasikan di branch ini.");
        note.setForeground(Color.GRAY);
        p.add(note, "top, gaptop 12");
        return p;
    }

    private void addNavButton(String key, String label) {
        JButton btn = new JButton(label);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setFont(btn.getFont().deriveFont(Font.PLAIN, 14f));
        btn.setForeground(Color.WHITE);
        btn.setBackground(UiTheme.NAVY);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 14));
        btn.addActionListener(e -> selectMenu(key));
        navButtons.put(key, btn);
    }

    private void selectMenu(String key) {
        this.activeMenu = key;
        cardLayout.show(contentPanel, key);
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(key);
            JButton btn = entry.getValue();
            btn.setBackground(active ? UiTheme.NAVY_ACTIVE : UiTheme.NAVY);
            btn.setFont(btn.getFont().deriveFont(active ? Font.BOLD : Font.PLAIN, 14f));
        }
    }

    private void applyResponsiveLayout(boolean compact) {
        this.isCompact = compact;
        getContentPane().removeAll();
        navPanel.removeAll();
        navPanel.setBackground(UiTheme.NAVY);

        lblRealtime.setForeground(UiTheme.SUBTITLE_LIGHT);
        lblRealtime.setFont(lblRealtime.getFont().deriveFont(Font.PLAIN, 11.5f));

        if (compact) {
            setLayout(new MigLayout("fill, insets 0, gap 0", "[grow]", "[][grow]"));
            navPanel.setLayout(new MigLayout("fillx, insets 6 10 6 10, gap 4", "", "[]"));
            for (JButton btn : navButtons.values()) {
                btn.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                navPanel.add(btn);
            }
            navPanel.add(lblRealtime, "pushx, right");
            add(navPanel, "growx, wrap");
            add(contentPanel, "grow");
        } else {
            setLayout(new MigLayout("fill, insets 0, gap 0", "[200!][grow]", "[grow]"));
            navPanel.setLayout(new MigLayout("fill, insets 18 0 14 0, wrap 1, gapy 2", "[grow]", "[][][][][][][][][grow][]"));

            JLabel brand = new JLabel("CRAFTEK COMPUTER", SwingConstants.CENTER);
            brand.setFont(brand.getFont().deriveFont(Font.BOLD, 15f));
            brand.setForeground(Color.WHITE);
            navPanel.add(brand, "growx");

            JLabel sub = new JLabel("Counter Laptop", SwingConstants.CENTER);
            sub.setFont(sub.getFont().deriveFont(Font.PLAIN, 11.5f));
            sub.setForeground(UiTheme.SUBTITLE_LIGHT);
            navPanel.add(sub, "growx, gapbottom 18");

            for (JButton btn : navButtons.values()) {
                btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 14));
                navPanel.add(btn, "growx, h 38!");
            }

            navPanel.add(new JLabel(), "growy");
            lblRealtime.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 12));
            navPanel.add(lblRealtime, "growx");

            add(navPanel, "growy");
            add(contentPanel, "grow");
        }

        selectMenu(activeMenu);
        revalidate();
        repaint();
    }

    public void setRealtimeStatus(boolean connected) {
        SwingUtilities.invokeLater(() -> {
            lblRealtime.setText(connected ? "● Realtime: Online" : "○ Realtime: Offline");
            lblRealtime.setForeground(connected ? new Color(0x86, 0xEF, 0xAC) : UiTheme.SUBTITLE_LIGHT);
        });
    }

    public PembayaranServisPanel getPembayaranServisPanel() { return pembayaranServisPanel; }
    public PenjualanPanel getPenjualanPanel() { return penjualanPanel; }
    public LaporanPanel getLaporanPanel() { return laporanPanel; }
}
