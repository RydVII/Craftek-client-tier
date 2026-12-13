package view.component;

import view.Theme;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;

/**
 * Tombol berwarna dengan sudut membulat (biru / hijau / merah / abu) seperti pada mockup.
 * Dilukis sendiri agar warna tetap konsisten, termasuk saat nonaktif.
 */
public class ColorButton extends JButton {

    private final Color base;
    private boolean hover;
    private boolean pressed;

    public ColorButton(String text, Color base) {
        super(text);
        this.base = base;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setForeground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                pressed = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                pressed = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                pressed = false;
                repaint();
            }
        });
    }

    public static ColorButton blue(String text) { return new ColorButton(text, Theme.PRIMARY); }

    public static ColorButton green(String text) { return new ColorButton(text, Theme.SUCCESS); }

    public static ColorButton red(String text) { return new ColorButton(text, Theme.DANGER); }

    public static ColorButton gray(String text) { return new ColorButton(text, Theme.SECONDARY); }

    /** Memilih warna dari teks tombol (Hapus/Batal = merah, Tambah/Bayar = hijau, dst.). */
    public static ColorButton of(String text) {
        String t = text.toLowerCase();
        if (t.contains("hapus") || t.contains("batal")) {
            return red(text);
        }
        if (t.contains("tambah") || t.contains("simpan") || t.contains("bayar")) {
            return green(text);
        }
        if (t.contains("muat ulang") || t.contains("reset") || t.contains("bersihkan") || t.contains("ekspor")
                || t.contains("prev") || t.contains("next")) {
            return gray(text);
        }
        return blue(text);
    }

    private static Color blend(Color a, Color b, double ratio) {
        int r = (int) Math.round(a.getRed() * (1 - ratio) + b.getRed() * ratio);
        int g = (int) Math.round(a.getGreen() * (1 - ratio) + b.getGreen() * ratio);
        int bl = (int) Math.round(a.getBlue() * (1 - ratio) + b.getBlue() * ratio);
        return new Color(r, g, bl);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        Color fill;
        if (!isEnabled()) {
            fill = blend(base, Color.WHITE, 0.6);
        } else if (pressed) {
            fill = blend(base, Color.BLACK, 0.3);
        } else if (hover) {
            fill = blend(base, Color.BLACK, 0.15);
        } else {
            fill = base;
        }
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);

        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(getText())) / 2;
        int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
        g2.setColor(isEnabled() ? Color.WHITE : new Color(255, 255, 255, 235));
        g2.drawString(getText(), x, y);
        g2.dispose();
    }
}
