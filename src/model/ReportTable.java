package model;

import java.util.List;

/** Hasil sebuah laporan: judul kolom, baris data, dan ringkasan (total). */
public class ReportTable {

    private final String[] columns;
    private final List<Object[]> rows;
    private final String summary;

    public ReportTable(String[] columns, List<Object[]> rows, String summary) {
        this.columns = columns;
        this.rows = rows;
        this.summary = summary;
    }

    public String[] getColumns() {
        return columns;
    }

    public List<Object[]> getRows() {
        return rows;
    }

    public String getSummary() {
        return summary;
    }
}
