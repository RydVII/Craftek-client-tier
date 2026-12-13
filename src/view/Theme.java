package view;

import model.table.ListTableModel;
import util.Format;
import util.Money;
import java.awt.Color;
import java.awt.Component;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.util.Collections;
import java.time.LocalDate;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumnModel;

/** Tampilan seragam: look and feel, warna, font, dan gaya tabel (mengikuti mockup laporan). */
public final class Theme {

    public static final Color PRIMARY = new Color(0x1F4E79);
    public static final Color SIDEBAR = PRIMARY;
    public static final Color SIDEBAR_HOVER = new Color(0x28608F);
    public static final Color SIDEBAR_ACTIVE = new Color(0x2E6DA4);
    public static final Color SUCCESS = new Color(0x2E7D32);
    public static final Color DANGER = new Color(0xC62828);
    public static final Color SECONDARY = new Color(0x6B7280);
    public static final Color MUTED = new Color(0x6B7280);
    public static final Color PANEL_GRAY = new Color(0xEEEEEE);
    public static final Color BORDER = new Color(0xD1D5DB);
    public static final Color CARD_BLUE = new Color(0xE8EEF6);
    public static final Color DANGER_BG = new Color(0xFDE2E2);
    public static final Font TITLE = new Font(Font.SANS_SERIF, Font.BOLD, 20);
    public static final Font SUBTITLE = new Font(Font.SANS_SERIF, Font.PLAIN, 12);

    private Theme() {
    }

    /** Memasang FlatLaf (lib/flatlaf-*.jar) dengan warna aksen dan sudut membulat. */
    public static void install() {
        FlatLaf.setGlobalExtraDefaults(Collections.singletonMap("@accentColor", "#1F4E79"));
        UIManager.put("Button.arc", 8);
        UIManager.put("Component.arc", 6);
        UIManager.put("TextComponent.arc", 6);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
        FlatLightLaf.setup();

        // dipasang setelah setup() agar menimpa bawaan FlatLaf
        UIManager.put("Panel.background", Color.WHITE);
        UIManager.put("Table.background", Color.WHITE);
        UIManager.put("Table.alternateRowColor", new Color(0xF0F3F8));
        UIManager.put("Table.selectionBackground", new Color(0xC9DCF0));
        UIManager.put("Table.selectionInactiveBackground", new Color(0xC9DCF0));
        UIManager.put("Table.selectionForeground", new Color(0x1F1F1F));
        UIManager.put("Table.selectionInactiveForeground", new Color(0x1F1F1F));
        UIManager.put("Table.sortIconColor", Color.WHITE);
        UIManager.put("TableHeader.background", PRIMARY);
        UIManager.put("TableHeader.foreground", Color.WHITE);
        UIManager.put("TableHeader.separatorColor", new Color(0x3B6C9A));
        UIManager.put("TableHeader.bottomSeparatorColor", PRIMARY);
        UIManager.put("TableHeader.height", 28);
    }

    /** Gaya tabel: header biru, tinggi baris, sorter, renderer rupiah / tanggal, pilih satu baris. */
    public static void styleTable(JTable table) {
        table.setRowHeight(26);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(table.getTableHeader().getFont().deriveFont(Font.BOLD));
        TableCellRenderer header = table.getTableHeader().getDefaultRenderer();
        if (header instanceof DefaultTableCellRenderer) {
            ((DefaultTableCellRenderer) header).setHorizontalAlignment(SwingConstants.LEFT);
        }
        table.setDefaultRenderer(Money.class, new MoneyRenderer());
        table.setDefaultRenderer(LocalDate.class, new DateRenderer());
    }

    /** Mengatur lebar awal kolom berdasarkan lebar relatif pada {@link ListTableModel}. */
    public static void applyColumnWidths(JTable table, ListTableModel<?> model) {
        TableColumnModel cm = table.getColumnModel();
        for (int i = 0; i < cm.getColumnCount() && i < model.getColumnCount(); i++) {
            cm.getColumn(i).setPreferredWidth(model.getColumnWidth(i));
        }
    }

    private static final class MoneyRenderer extends DefaultTableCellRenderer {
        MoneyRenderer() {
            setHorizontalAlignment(SwingConstants.RIGHT);
        }
    }

    private static final class DateRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean sel, boolean focus, int r, int c) {
            return super.getTableCellRendererComponent(t, value == null ? "-" : Format.date((LocalDate) value), sel, focus, r, c);
        }
    }
}
