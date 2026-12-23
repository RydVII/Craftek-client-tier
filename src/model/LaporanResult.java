package model;

import java.util.List;

public class LaporanResult {
    private List<String> columns;
    private List<String> types;
    private List<List<Object>> rows;
    private String summary;

    public LaporanResult() {}

    public List<String> getColumns() { return columns; }
    public List<String> getTypes() { return types; }
    public List<List<Object>> getRows() { return rows; }
    public String getSummary() { return summary; }
}
