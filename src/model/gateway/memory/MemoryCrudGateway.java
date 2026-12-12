package model.gateway.memory;

import model.gateway.CrudGateway;
import model.gateway.GatewayException;
import model.Identifiable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Kerangka CRUD generik di atas {@link MemoryStore}. */
abstract class MemoryCrudGateway<T extends Identifiable> implements CrudGateway<T> {

    protected final MemoryStore db = MemoryStore.get();

    protected abstract Map<String, T> table();

    protected abstract String prefix();

    protected abstract int digits();

    /** @param kw kata kunci huruf kecil (tidak kosong) */
    protected abstract boolean matches(T entity, String kw);

    /** Hook validasi aturan bisnis sebelum simpan. */
    protected void validate(T entity, boolean isNew) throws GatewayException {
    }

    /** Hook pemeriksaan relasi (foreign key) sebelum hapus. */
    protected void checkDelete(String id) throws GatewayException {
    }

    protected static boolean has(String text, String kw) {
        return text != null && text.toLowerCase().contains(kw);
    }

    @Override
    public List<T> findAll() {
        db.delay();
        synchronized (db) {
            return new ArrayList<>(table().values());
        }
    }

    @Override
    public List<T> search(String keyword) {
        db.delay();
        String kw = keyword == null ? "" : keyword.trim().toLowerCase();
        List<T> result = new ArrayList<>();
        synchronized (db) {
            for (T e : table().values()) {
                if (kw.isEmpty() || matches(e, kw)) {
                    result.add(e);
                }
            }
        }
        return result;
    }

    @Override
    public T findById(String id) {
        synchronized (db) {
            return table().get(id);
        }
    }

    @Override
    public T create(T entity) throws GatewayException {
        db.delay();
        synchronized (db) {
            validate(entity, true);
            entity.setId(MemoryStore.nextId(table(), prefix(), digits()));
            table().put(entity.getId(), entity);
            return entity;
        }
    }

    @Override
    public void update(T entity) throws GatewayException {
        db.delay();
        synchronized (db) {
            if (!table().containsKey(entity.getId())) {
                throw new GatewayException("Data dengan ID " + entity.getId() + " tidak ditemukan.");
            }
            validate(entity, false);
            table().put(entity.getId(), entity);
        }
    }

    @Override
    public void delete(String id) throws GatewayException {
        db.delay();
        synchronized (db) {
            if (!table().containsKey(id)) {
                throw new GatewayException("Data dengan ID " + id + " tidak ditemukan.");
            }
            checkDelete(id);
            table().remove(id);
        }
    }
}
