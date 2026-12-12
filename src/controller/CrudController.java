package controller;

import model.gateway.CrudGateway;
import model.Identifiable;
import model.table.ListTableModel;
import util.AsyncTask;
import util.ValidationException;
import view.component.CrudPanel;

/**
 * Controller generik untuk sub-modul CRUD (pola MVC).
 *
 * <ul>
 *   <li><b>Model</b>  : entity {@code T}, {@link ListTableModel}, dan {@link CrudGateway}</li>
 *   <li><b>View</b>   : {@link CrudPanel} (hanya tampilan + event)</li>
 *   <li><b>Controller</b>: kelas ini - menghubungkan event view ke gateway dan memperbarui view</li>
 * </ul>
 *
 * Seluruh akses data dijalankan lewat {@link AsyncTask} (SwingWorker) agar UI tidak freeze.
 */
public abstract class CrudController<T extends Identifiable, V extends CrudPanel<T>> implements Refreshable {

    protected final V view;
    protected final CrudGateway<T> gateway;
    private final ListTableModel<T> model;
    private final String entityName;
    private String keyword = "";

    protected CrudController(V view, CrudGateway<T> gateway, ListTableModel<T> model, String entityName) {
        this.view = view;
        this.gateway = gateway;
        this.model = model;
        this.entityName = entityName;
        bind();
    }

    /** Membaca isian form menjadi entity. {@code selected} = null saat menambah data baru. */
    protected abstract T buildEntity(T selected) throws ValidationException;

    /** Memuat data pendukung (mis. isi combo box). Dijalankan di background thread. */
    protected void fetchLookups() throws Exception {
    }

    /** Menerapkan data pendukung ke view. Dijalankan di EDT setelah {@link #fetchLookups()}. */
    protected void applyLookups() {
    }

    protected static String idOf(Identifiable entity) {
        return entity == null ? null : entity.getId();
    }

    // ------------------------------------------------------------------ pengikatan event

    private void bind() {
        view.addCariListener(e -> {
            keyword = view.getKeyword();
            load();
        });
        view.addRefreshListener(e -> load());
        view.addTambahListener(e -> tambah());
        view.addUbahListener(e -> ubah());
        view.addHapusListener(e -> hapus());
        view.addResetListener(e -> resetForm());
        view.addSelectionListener(this::onSelectionChanged);
    }

    /** Dipanggil sekali oleh MainController saat halaman pertama dibuat. */
    public void init() {
        view.setTableModel(model);
        view.clearForm();
        view.setEditMode(false);
        load();
    }

    @Override
    public void refresh() {
        load();
    }

    // ------------------------------------------------------------------ aksi

    private void load() {
        final String kw = keyword;
        AsyncTask.run(view, () -> {
            fetchLookups();
            return kw.isEmpty() ? gateway.findAll() : gateway.search(kw);
        }, rows -> {
            applyLookups();
            model.setRows(rows);
        }, this::fail);
    }

    private void tambah() {
        T entity;
        try {
            entity = buildEntity(null);
        } catch (ValidationException ex) {
            view.showWarning(ex.getMessage());
            return;
        }
        AsyncTask.run(view, () -> gateway.create(entity), saved -> {
            view.showInfo(entityName + " berhasil ditambahkan dengan ID " + saved.getId() + ".");
            resetForm();
            load();
        }, this::fail);
    }

    private void ubah() {
        T selected = selected();
        if (selected == null) {
            view.showWarning("Pilih data pada tabel terlebih dahulu.");
            return;
        }
        T entity;
        try {
            entity = buildEntity(selected);
        } catch (ValidationException ex) {
            view.showWarning(ex.getMessage());
            return;
        }
        AsyncTask.runVoid(view, () -> gateway.update(entity), () -> {
            view.showInfo(entityName + " " + entity.getId() + " berhasil diubah.");
            resetForm();
            load();
        }, this::fail);
    }

    private void hapus() {
        T selected = selected();
        if (selected == null) {
            view.showWarning("Pilih data pada tabel terlebih dahulu.");
            return;
        }
        if (!view.confirm("Hapus " + entityName.toLowerCase() + " " + selected + " ?")) {
            return;
        }
        AsyncTask.runVoid(view, () -> gateway.delete(selected.getId()), () -> {
            view.showInfo(entityName + " berhasil dihapus.");
            resetForm();
            load();
        }, this::fail);
    }

    private void resetForm() {
        view.clearSelection();
        view.clearForm();
        view.setEditMode(false);
    }

    private void onSelectionChanged() {
        T selected = selected();
        if (selected != null) {
            view.fillForm(selected);
            view.setEditMode(true);
        } else {
            view.clearForm();
            view.setEditMode(false);
        }
    }

    private T selected() {
        int row = view.getSelectedModelRow();
        return row < 0 ? null : model.getRow(row);
    }

    protected void fail(Exception ex) {
        if (ex instanceof ValidationException) {
            view.showWarning(ex.getMessage());
        } else {
            view.showError(ex.getMessage() == null ? ex.toString() : ex.getMessage());
        }
    }
}
