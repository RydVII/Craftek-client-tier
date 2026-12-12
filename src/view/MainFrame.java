package view;

import config.AppConfig;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.util.EnumMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 * Frame utama (View): menu bar 6 modul + area konten bergaya CardLayout + status bar.
 * Frame hanya menyusun tampilan; perpindahan halaman diatur {@code MainController}.
 */
public class MainFrame extends JFrame {

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JLabel lblStatus = new JLabel(" ");
    private final Map<Page, JMenuItem> items = new EnumMap<>(Page.class);
    private final JMenuItem miKeluar = new JMenuItem("Keluar");
    private final JMenuItem miTentang = new JMenuItem("Tentang Aplikasi");

    public MainFrame() {
        super(AppConfig.APP_TITLE);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(760, 520));
        setSize(1200, 740);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        setJMenuBar(buildMenuBar());
        add(content, BorderLayout.CENTER);
        lblStatus.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        add(lblStatus, BorderLayout.SOUTH);

        miKeluar.addActionListener(e -> dispose());
        miTentang.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Craftek Computer - Client Tier (MVC)\nTugas Besar Pemrograman Berorientasi Objek\n"
                + "Mode data: " + AppConfig.gatewayMode().toUpperCase(),
                "Tentang", JOptionPane.INFORMATION_MESSAGE));
    }

    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu berkas = new JMenu("Berkas");
        berkas.add(menuItem(Page.BERANDA));
        berkas.addSeparator();
        berkas.add(miKeluar);
        bar.add(berkas);

        int no = 1;
        for (String group : Page.groups()) {
            JMenu menu = new JMenu(no++ + ". " + group);
            for (Page p : Page.inGroup(group)) {
                menu.add(menuItem(p));
            }
            bar.add(menu);
        }

        JMenu bantuan = new JMenu("Bantuan");
        bantuan.add(miTentang);
        bar.add(bantuan);
        return bar;
    }

    private JMenuItem menuItem(Page page) {
        JMenuItem item = new JMenuItem(page.getTitle());
        items.put(page, item);
        return item;
    }

    // ------------------------------------------------------------------ API untuk Controller

    public void addMenuListener(Page page, Runnable action) {
        items.get(page).addActionListener(e -> action.run());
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
