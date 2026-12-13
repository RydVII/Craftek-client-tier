package view.component;

import view.Page;
import view.Theme;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Tab sub-modul pada satu menu (mis. "Data Pelanggan | Data Perangkat").
 * Tab aktif berwarna biru tua, tab lain abu muda; klik tab membuka halaman tersebut.
 */
public class PageTabs extends JPanel {

    private static final Color TAB_IDLE = new Color(0xE5E7EB);
    private static final Color TAB_HOVER = new Color(0xD1D5DB);

    private final String group;

    public PageTabs(Page current, Consumer<Page> onOpen) {
        super(new FlowLayout(FlowLayout.LEFT, 2, 0));
        setOpaque(false);
        this.group = current.getGroup();
        for (Page p : Page.inGroup(group)) {
            add(tab(p, p == current, onOpen));
        }
    }

    /** Nama menu utama; dipakai sebagai judul halaman. */
    public String getGroup() {
        return group;
    }

    private static JLabel tab(Page page, boolean active, Consumer<Page> onOpen) {
        JLabel tab = new JLabel(page.getTitle());
        tab.setOpaque(true);
        tab.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
        tab.setFont(tab.getFont().deriveFont(active ? Font.BOLD : Font.PLAIN));
        tab.setForeground(active ? Color.WHITE : new Color(0x374151));
        tab.setBackground(active ? Theme.PRIMARY : TAB_IDLE);
        if (!active) {
            tab.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            tab.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    tab.setBackground(TAB_HOVER);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    tab.setBackground(TAB_IDLE);
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    onOpen.accept(page);
                }
            });
        }
        return tab;
    }
}
