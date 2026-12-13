package view;

import config.AppConfig;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import net.miginfocom.swing.MigLayout;
import java.awt.Color;

/**
 * Frame utama (View): sidebar biru berisi 6 menu + area konten bergaya CardLayout + status bar.
 * Frame hanya menyusun tampilan; perpindahan halaman diatur {@code MainController}.
 */
public class MainFrame extends JFrame {

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JLabel lblStatus = new JLabel(" ");
    private final Map<String, SidebarItem> navItems = new LinkedHashMap<>();
    private final Map<String, Runnable> navActions = new LinkedHashMap<>();
    private Runnable onHome;

    public MainFrame() {
        super(AppConfig.APP_TITLE);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setSize(1200, 730);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(buildSidebar(), BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
        lblStatus.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        lblStatus.setForeground(Theme.MUTED);
        lblStatus.setFont(lblStatus.getFont().deriveFont(11f));
        add(lblStatus, BorderLayout.SOUTH);
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel(new MigLayout("insets 0, wrap 1, gapy 0, fillx", "[grow,fill]", ""));
        side.setBackground(Theme.SIDEBAR);
        side.setPreferredSize(new Dimension(190, 10));

        JPanel brand = new JPanel(new MigLayout("insets 18 16 18 16, wrap 1, gapy 2", "[grow,fill]"));
        brand.setOpaque(false);
        brand.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JLabel name = new JLabel("CRAFTEK COMPUTER");
        name.setForeground(Color.WHITE);
        name.setFont(name.getFont().deriveFont(Font.BOLD, 14f));
        JLabel sub = new JLabel("Counter Laptop");
        sub.setForeground(new Color(0xC7D6E6));
        sub.setFont(sub.getFont().deriveFont(11f));
        brand.add(name);
        brand.add(sub);
        MouseAdapter home = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (onHome != null) {
                    onHome.run();
                }
            }
        };
        brand.addMouseListener(home);
        name.addMouseListener(home);
        sub.addMouseListener(home);
        side.add(brand);

        for (String group : Page.groups()) {
            SidebarItem item = new SidebarItem(group, () -> {
                Runnable action = navActions.get(group);
                if (action != null) {
                    action.run();
                }
            });
            navItems.put(group, item);
            side.add(item);
        }
        return side;
    }

    /** Item menu pada sidebar: biru tua, berubah warna saat disorot / aktif. */
    private static final class SidebarItem extends JLabel {
        private boolean active;
        private boolean hover;

        SidebarItem(String text, Runnable action) {
            super(text);
            setOpaque(true);
            setForeground(Color.WHITE);
            setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            refresh();
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    refresh();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    refresh();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    action.run();
                }
            });
        }

        void setActive(boolean active) {
            this.active = active;
            refresh();
        }

        private void refresh() {
            setBackground(active ? Theme.SIDEBAR_ACTIVE : hover ? Theme.SIDEBAR_HOVER : Theme.SIDEBAR);
            setFont(getFont().deriveFont(active ? Font.BOLD : Font.PLAIN));
        }
    }

    // ------------------------------------------------------------------ API untuk Controller

    /** Aksi saat item sidebar (nama menu utama) diklik. */
    public void addNavListener(String group, Runnable action) {
        navActions.put(group, action);
    }

    /** Aksi saat judul "CRAFTEK COMPUTER" di sidebar diklik (kembali ke Beranda). */
    public void addHomeListener(Runnable action) {
        this.onHome = action;
    }

    /** Menandai item sidebar yang aktif; null = tidak ada (Beranda). */
    public void setActiveGroup(String group) {
        navItems.forEach((g, item) -> item.setActive(g.equals(group)));
    }

    public void addPage(String key, JComponent component) {
        content.add(component, key);
    }

    public void showPage(String key) {
        cards.show(content, key);
    }

    public void setStatus(String text) {
        lblStatus.setText(text);
    }
}
