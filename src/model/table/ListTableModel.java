package model.table;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javax.swing.table.AbstractTableModel;

/**
 * TableModel generik berbasis daftar entity. Subclass cukup mendaftarkan kolom
 * lewat {@link #addColumn(String, Class, Function, int)}.
 *
 * <p>Mendukung paginasi: setelah {@link #setPageSize(int)} diisi (&gt; 0), tabel hanya
 * menampilkan baris pada halaman aktif. Indeks baris yang dipakai JTable / controller
 * (mis. {@link #getRow(int)}) selalu relatif terhadap halaman aktif.</p>
 */
public class ListTableModel<T> extends AbstractTableModel {

    private record Column<T>(String name, Class<?> type, Function<T, Object> getter, int width) {
    }

    private final List<Column<T>> columns = new ArrayList<>();
    private List<T> all = new ArrayList<>();
    private List<T> rows = new ArrayList<>();   // baris pada halaman aktif
    private int pageSize;                       // 0 = tanpa paginasi
    private int page;                           // 0-based

    protected void addColumn(String name, Class<?> type, Function<T, Object> getter, int width) {
        columns.add(new Column<>(name, type, getter, width));
    }

    public void setRows(List<T> data) {
        all = new ArrayList<>(data);
        slice();
        fireTableDataChanged();
    }

    /** Baris pada halaman aktif; null bila indeks di luar halaman. */
    public T getRow(int index) {
        return index >= 0 && index < rows.size() ? rows.get(index) : null;
    }

    /** Seluruh baris (semua halaman). */
    public List<T> getRows() {
        return new ArrayList<>(all);
    }

    // ------------------------------------------------------------------ paginasi

    public void setPageSize(int size) {
        this.pageSize = Math.max(0, size);
        this.page = 0;
        slice();
        fireTableDataChanged();
    }

    public int getPage() {
        return page;
    }

    public int getPageCount() {
        return pageSize <= 0 ? 1 : Math.max(1, (all.size() + pageSize - 1) / pageSize);
    }

    public int getTotalRows() {
        return all.size();
    }

    public boolean hasPrevPage() {
        return page > 0;
    }

    public boolean hasNextPage() {
        return page < getPageCount() - 1;
    }

    public void prevPage() {
        if (hasPrevPage()) {
            page--;
            slice();
            fireTableDataChanged();
        }
    }

    public void nextPage() {
        if (hasNextPage()) {
            page++;
            slice();
            fireTableDataChanged();
        }
    }

    /** Kembali ke halaman pertama tanpa memicu event (dipakai sebelum memuat hasil pencarian baru). */
    public void resetPage() {
        page = 0;
        slice();
    }

    private void slice() {
        if (pageSize <= 0) {
            page = 0;
            rows = new ArrayList<>(all);
            return;
        }
        page = Math.min(page, getPageCount() - 1);
        int from = page * pageSize;
        rows = new ArrayList<>(all.subList(from, Math.min(all.size(), from + pageSize)));
    }

    /** Lebar relatif kolom, dipakai untuk mengatur lebar awal kolom JTable. */
    public int getColumnWidth(int column) {
        return columns.get(column).width();
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return columns.size();
    }

    @Override
    public String getColumnName(int column) {
        return columns.get(column).name();
    }

    @Override
    public Class<?> getColumnClass(int column) {
        return columns.get(column).type();
    }

    @Override
    public Object getValueAt(int row, int column) {
        return columns.get(column).getter().apply(rows.get(row));
    }
}
