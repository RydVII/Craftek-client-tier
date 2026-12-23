package util;

import model.LaporanResult;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class ReportExporter {

    private ReportExporter() {}

    public static void exportCsv(File file, String judul, String periode, LaporanResult data) throws Exception {
        try (BufferedWriter w = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            w.write("\uFEFF"); // UTF-8 BOM agar Excel membaca karakter dengan benar
            w.write(escapeCsv(judul));
            w.newLine();
            w.write(escapeCsv("Periode: " + periode));
            w.newLine();
            w.newLine();

            List<String> cols = data.getColumns();
            for (int i = 0; i < cols.size(); i++) {
                if (i > 0) w.write(",");
                w.write(escapeCsv(cols.get(i)));
            }
            w.newLine();

            List<String> types = data.getTypes();
            for (List<Object> row : data.getRows()) {
                for (int i = 0; i < row.size(); i++) {
                    if (i > 0) w.write(",");
                    String type = (types != null && i < types.size()) ? types.get(i) : "text";
                    w.write(escapeCsv(formatCell(row.get(i), type)));
                }
                w.newLine();
            }

            w.newLine();
            w.write(escapeCsv(data.getSummary() != null ? data.getSummary() : ""));
            w.newLine();
        }
    }

    private static String formatCell(Object val, String type) {
        if (val == null) return "-";
        if ("money".equalsIgnoreCase(type)) {
            return FormatUtil.rupiah(val);
        }
        if ("number".equalsIgnoreCase(type) && val instanceof Number n) {
            return String.valueOf(n.longValue());
        }
        return val.toString();
    }

    private static String escapeCsv(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
}
