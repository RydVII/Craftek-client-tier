package view;

import model.table.ListTableModel;
import util.Format;
import util.Money;
import java.awt.Color;
import java.awt.Component;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Font;
import java.awt.Insets;
import java.util.Collections;
import java.time.LocalDate;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableColumnModel;

/** Tampilan seragam: look and feel, warna, font, dan gaya tabel. */
public final class Theme {

    public static final Color PRIMARY = new Color(0x1F4E79);
    public static final Color MUTED = new Color(0x6B7280);
    public static final Color DANGER_BG = new Color(0xFDE2E2);
    public static final Font TITLE = new Font(Font.SANS_SERIF, Font.BOLD, 20);
    public static final Font SUBTITLE = new Font(Font.SANS_SERIF, Font.PLAIN, 12);

    private Theme() {
    }

    /** Memasang FlatLaf (lib/flatlaf-*.jar) dengan warna aksen dan sudut membulat. */
    public static void install() {
        FlatLaf.setGlobalExtraDefaults(Collections.singletonMap("@accentColor", "#1F4E79"));
        UIManager.put("Button.arc", 8);
        UIManager.put("Component.arc", 8);
        UIManager.put("TextComponent.arc", 6);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
        UIManager.put("Table.alternateRowColor", new Color(0xF3F6FA));
        UIManager.put("TitlePane.unifiedBackground", true);
        FlatLightLaf.setup();
    }

    /** Gaya tabel: tinggi baris, sorter, renderer rupiah / tanggal, pilih satu baris. */
    public static void styleTable(JTable table) {
        table.setRowHeight(26);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(table.getTableHeader().getFont().deriveFont(Font.BOLD));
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
