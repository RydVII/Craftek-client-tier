package view.component;

import model.Identifiable;
import java.util.List;
import javax.swing.JComboBox;

/** Utilitas JComboBox untuk entity ber-ID. */
public final class Combos {

    private Combos() {
    }

    /** Mengisi ulang pilihan sambil mempertahankan pilihan lama (berdasarkan ID). */
    public static <E extends Identifiable> void setOptions(JComboBox<E> box, List<E> items, boolean withEmpty) {
        String selectedId = box.getSelectedItem() instanceof Identifiable ? ((Identifiable) box.getSelectedItem()).getId() : null;
        box.removeAllItems();
        if (withEmpty) {
            box.addItem(null);
        }
        for (E item : items) {
            box.addItem(item);
        }
        if (selectedId != null) {
            selectById(box, selectedId);
        } else if (!withEmpty && box.getItemCount() > 0) {
            box.setSelectedIndex(0);
        }
    }

    public static <E extends Identifiable> void selectById(JComboBox<E> box, String id) {
        if (id == null) {
            box.setSelectedIndex(box.getItemCount() > 0 && box.getItemAt(0) == null ? 0 : -1);
            return;
        }
        for (int i = 0; i < box.getItemCount(); i++) {
            E item = box.getItemAt(i);
            if (item != null && id.equals(item.getId())) {
                box.setSelectedIndex(i);
                return;
            }
        }
        box.setSelectedIndex(-1);
    }

    @SuppressWarnings("unchecked")
    public static <E> E selected(JComboBox<E> box) {
        return (E) box.getSelectedItem();
    }
}
