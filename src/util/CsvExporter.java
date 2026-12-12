package util;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import javax.swing.table.TableModel;

/** Ekspor isi tabel ke berkas CSV (UTF-8, bisa dibuka di Excel). */
public final class CsvExporter {

    private CsvExporter() {
    }

    public static void write(File file, TableModel model) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
            w.write('\uFEFF'); // BOM agar Excel membaca UTF-8
            for (int c = 0; c < model.getColumnCount(); c++) {
                w.write(escape(model.getColumnName(c)));
                w.write(c < model.getColumnCount() - 1 ? ";" : "\n");
            }
            for (int r = 0; r < model.getRowCount(); r++) {
                for (int c = 0; c < model.getColumnCount(); c++) {
                    w.write(escape(cell(model.getValueAt(r, c))));
                    w.write(c < model.getColumnCount() - 1 ? ";" : "\n");
                }
            }
        }
    }

    private static String cell(Object v) {
        if (v == null) {
            return "";
        }
        if (v instanceof Money) {
            return String.valueOf(((Money) v).getAmount());
        }
        if (v instanceof java.time.LocalDate) {
            return Format.date((java.time.LocalDate) v);
        }
        return v.toString();
    }

    private static String escape(String s) {
        if (s.contains(";") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
}
