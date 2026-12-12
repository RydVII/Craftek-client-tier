package model.gateway.memory;

import model.gateway.GatewayException;
import model.gateway.StokMasukGateway;
import model.Barang;
import model.StokMasuk;
import java.util.Map;

/** Stok masuk: setiap perubahan otomatis menyesuaikan stok barang (aturan bisnis di sisi server). */
final class MemoryStokMasukGateway extends MemoryCrudGateway<StokMasuk> implements StokMasukGateway {

    @Override protected Map<String, StokMasuk> table() { return db.stokMasuk; }
    @Override protected String prefix() { return "SM"; }
    @Override protected int digits() { return 4; }

    @Override
    protected boolean matches(StokMasuk s, String kw) {
        Barang b = db.barang.get(s.getIdBarang());
        var sup = db.supplier.get(s.getIdSupplier());
        return has(s.getIdStokMasuk(), kw) || has(b == null ? null : b.getNamaBarang(), kw)
                || has(sup == null ? null : sup.getNamaSupplier(), kw);
    }

    @Override
    protected void validate(StokMasuk s, boolean isNew) throws GatewayException {
        if (!db.supplier.containsKey(s.getIdSupplier())) {
            throw new GatewayException("Supplier tidak ditemukan.");
        }
        if (!db.barang.containsKey(s.getIdBarang())) {
            throw new GatewayException("Barang tidak ditemukan.");
        }
        if (s.getJumlah() <= 0) {
            throw new GatewayException("Jumlah stok masuk harus lebih dari 0.");
        }
    }

    @Override
    public StokMasuk create(StokMasuk s) throws GatewayException {
        db.delay();
        synchronized (db) {
            validate(s, true);
            s.setId(MemoryStore.nextId(db.stokMasuk, prefix(), digits()));
            db.stokMasuk.put(s.getId(), s);
            Barang b = db.barang.get(s.getIdBarang());
            b.setStok(b.getStok() + s.getJumlah());
            return s;
        }
    }

    @Override
    public void update(StokMasuk s) throws GatewayException {
        db.delay();
        synchronized (db) {
            StokMasuk lama = db.stokMasuk.get(s.getId());
            if (lama == null) {
                throw new GatewayException("Data stok masuk tidak ditemukan.");
            }
            validate(s, false);
            Barang bLama = db.barang.get(lama.getIdBarang());
            if (bLama.getStok() - lama.getJumlah() < 0) {
                throw new GatewayException("Stok " + bLama.getNamaBarang() + " tidak mencukupi untuk mengubah data ini.");
            }
            bLama.setStok(bLama.getStok() - lama.getJumlah());
            Barang bBaru = db.barang.get(s.getIdBarang());
            bBaru.setStok(bBaru.getStok() + s.getJumlah());
            db.stokMasuk.put(s.getId(), s);
        }
    }

    @Override
    public void delete(String id) throws GatewayException {
        db.delay();
        synchronized (db) {
            StokMasuk lama = db.stokMasuk.get(id);
            if (lama == null) {
                throw new GatewayException("Data stok masuk tidak ditemukan.");
            }
            Barang b = db.barang.get(lama.getIdBarang());
            if (b.getStok() - lama.getJumlah() < 0) {
                throw new GatewayException("Stok " + b.getNamaBarang()
                        + " sudah terpakai, stok masuk ini tidak dapat dibatalkan.");
            }
            b.setStok(b.getStok() - lama.getJumlah());
            db.stokMasuk.remove(id);
        }
    }
}
