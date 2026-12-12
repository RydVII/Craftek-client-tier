package view.component;

import model.Barang;
import util.Format;
import java.awt.Component;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;

/** Renderer combo box: pilihan kosong dan barang (dengan harga & stok). */
public final class OptionRenderers {

    private OptionRenderers() {
    }

    /** Menampilkan {@code emptyText} saat nilainya null (mis. "Pelanggan umum"). */
    public static DefaultListCellRenderer withEmptyText(String emptyText) {
        return new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean sel, boolean focus) {
                return super.getListCellRendererComponent(list, value == null ? emptyText : value, index, sel, focus);
            }
        };
    }

    /** Barang ditampilkan: "BRG010 - Charger ... | Rp 175.000 | stok 20". */
    public static DefaultListCellRenderer barang(String emptyText) {
        return new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean sel, boolean focus) {
                String text = emptyText;
                if (value instanceof Barang) {
                    Barang b = (Barang) value;
                    text = b + "  |  " + Format.rupiah(b.getHarga()) + "  |  stok " + b.getStok();
                }
                return super.getListCellRendererComponent(list, text, index, sel, focus);
            }
        };
    }
}
