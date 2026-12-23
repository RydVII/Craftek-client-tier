package view;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

public final class UiTheme {
    public static final Color NAVY = new Color(0x1E, 0x49, 0x76);
    public static final Color NAVY_ACTIVE = new Color(0x2F, 0x6B, 0xA8);
    public static final Color BLUE_BTN = new Color(0x2B, 0x6C, 0xB0);
    public static final Color GREEN_BTN = new Color(0x2E, 0x7D, 0x32);
    public static final Color GRAY_BTN = new Color(0x64, 0x74, 0x8B);
    public static final Color TAB_INACTIVE_BG = new Color(0xE9, 0xED, 0xF2);
    public static final Color TAB_INACTIVE_FG = new Color(0x33, 0x41, 0x55);
    public static final Color CARD_BG = new Color(0xF1, 0xF5, 0xF9);
    public static final Color BORDER_COLOR = new Color(0xCB, 0xD5, 0xE1);
    public static final Color SUBTITLE_LIGHT = new Color(0xB8, 0xD0, 0xE8);

    private UiTheme() {}

    public static void styleButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(btn.getFont().deriveFont(Font.BOLD, 12.5f));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("JButton.buttonType", "roundRect");
    }

    public static void styleTabButton(JButton btn, boolean active) {
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setFont(btn.getFont().deriveFont(active ? Font.BOLD : Font.PLAIN, 12.5f));
        if (active) {
            btn.setBackground(NAVY);
            btn.setForeground(Color.WHITE);
            btn.setBorder(BorderFactory.createEmptyBorder(7, 16, 7, 16));
        } else {
            btn.setBackground(TAB_INACTIVE_BG);
            btn.setForeground(TAB_INACTIVE_FG);
            btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_COLOR),
                    BorderFactory.createEmptyBorder(6, 15, 6, 15)
            ));
        }
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(28);
        table.setShowGrid(true);
        table.setGridColor(new Color(0xE2, 0xE8, 0xF0));
        table.setSelectionBackground(new Color(0xD6, 0xE6, 0xF5));
        table.setSelectionForeground(new Color(0x0F, 0x17, 0x2A));
        table.setBackground(Color.WHITE);

        JTableHeader header = table.getTableHeader();
        header.setBackground(NAVY);
        header.setForeground(Color.WHITE);
        header.setFont(header.getFont().deriveFont(Font.BOLD, 12.5f));
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 32));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                lbl.setBackground(NAVY);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(lbl.getFont().deriveFont(Font.BOLD, 12.5f));
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(0x3B, 0x6B, 0x99)),
                        BorderFactory.createEmptyBorder(0, 8, 0, 8)
                ));
                return lbl;
            }
        });
    }
}
