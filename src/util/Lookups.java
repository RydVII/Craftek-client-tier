package util;

import model.Identifiable;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Pemetaan id -> teks tampilan, dipakai tabel untuk menampilkan nama dari kunci asing. */
public final class Lookups {

    private Lookups() {
    }

    public static Map<String, String> names(List<? extends Identifiable> items) {
        Map<String, String> map = new LinkedHashMap<>();
        for (Identifiable item : items) {
            map.put(item.getId(), item.toString());
        }
        return map;
    }

    public static String name(Map<String, String> map, String id) {
        if (id == null) {
            return "-";
        }
        return map.getOrDefault(id, id);
    }
}
