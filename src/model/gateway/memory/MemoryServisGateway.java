package model.gateway.memory;

import model.gateway.GatewayException;
import model.gateway.ServisGateway;
import model.Barang;
import model.DetailServis;
import model.Layanan;
import model.Servis;
import model.StatusServis;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Servis + detail servis, termasuk aturan alur status dan pemotongan stok suku cadang. */
final class MemoryServisGateway extends MemoryCrudGateway<Servis> implements ServisGateway {

    @Override protected Map<String, Servis> table() { return db.servis; }
    @Override protected String prefix() { return "SRV"; }
    @Override protected int digits() { return 4; }

    @Override
    protected boolean matches(Servis s, String kw) {
        var p = db.perangkat.get(s.getIdPerangkat());
        var pel = p == null ? null : db.pelanggan.get(p.getIdPelanggan());
        return has(s.getIdServis(), kw) || has(s.getKeluhan(), kw) || has(s.getStatus().getLabel(), kw)
                || has(p == null ? null : p.getMerk() + " " + p.getTipe(), kw)
                || has(pel == null ? null : pel.getNama(), kw);
    }

    @Override
    protected void validate(Servis s, boolean isNew) throws GatewayException {
        if (!db.perangkat.containsKey(s.getIdPerangkat())) {
            throw new GatewayException("Perangkat tidak ditemukan.");
        }
        if (!db.teknisi.containsKey(s.getIdTeknisi())) {
            throw new GatewayException("Teknisi tidak ditemukan.");
        }
        if (isNew) {
            s.setStatus(StatusServis.MENUNGGU);
            s.setTanggalSelesai(null);
        }
        if (s.getTanggalSelesai() != null && s.getTanggalSelesai().isBefore(s.getTanggalMasuk())) {
            throw new GatewayException("Tanggal selesai tidak boleh sebelum tanggal masuk.");
        }
    }

    @Override
    protected void checkDelete(String id) throws GatewayException {
        if (db.detailServis.values().stream().anyMatch(d -> id.equals(d.getIdServis()))) {
            throw new GatewayException("Servis tidak dapat dihapus karena sudah memiliki detail layanan.");
        }
        if (db.pembayaran.values().stream().anyMatch(p -> id.equals(p.getIdServis()))) {
            throw new GatewayException("Servis tidak dapat dihapus karena sudah dibayar.");
        }
    }

    @Override
    public List<Servis> findByStatus(StatusServis status) {
        db.delay();
        synchronized (db) {
            List<Servis> result = new ArrayList<>();
            for (Servis s : db.servis.values()) {
                if (status == null || s.getStatus() == status) {
                    result.add(s);
                }
            }
            return result;
        }
    }

    @Override
    public List<DetailServis> detailOf(String idServis) {
        db.delay();
        synchronized (db) {
            List<DetailServis> result = new ArrayList<>();
            for (DetailServis d : db.detailServis.values()) {
                if (d.getIdServis().equals(idServis)) {
                    result.add(d);
                }
            }
            return result;
        }
    }

    @Override
    public DetailServis addDetail(DetailServis d) throws GatewayException {
        db.delay();
        synchronized (db) {
            Servis s = db.servis.get(d.getIdServis());
            if (s == null) {
                throw new GatewayException("Servis tidak ditemukan.");
            }
            if (s.getStatus() == StatusServis.SELESAI || s.getStatus() == StatusServis.DIAMBIL) {
                throw new GatewayException("Detail tidak dapat diubah karena servis sudah " + s.getStatus().getLabel().toLowerCase() + ".");
            }
            Layanan l = db.layanan.get(d.getIdLayanan());
            if (l == null) {
                throw new GatewayException("Layanan tidak ditemukan.");
            }
            long subtotal = l.getBiayaJasa();
            if (d.getIdBarang() != null) {
                Barang b = db.barang.get(d.getIdBarang());
                if (b == null) {
                    throw new GatewayException("Barang tidak ditemukan.");
                }
                if (d.getJumlah() <= 0) {
                    throw new GatewayException("Jumlah barang harus lebih dari 0.");
                }
                if (b.getStok() < d.getJumlah()) {
                    throw new GatewayException("Stok " + b.getNamaBarang() + " tidak cukup (tersisa " + b.getStok() + ").");
                }
                b.setStok(b.getStok() - d.getJumlah());
                subtotal += (long) b.getHarga() * d.getJumlah();
            } else {
                d.setJumlah(1);
            }
            d.setSubtotal((int) subtotal);
            d.setIdDetail(MemoryStore.nextId(db.detailServis, "DS", 5));
            db.detailServis.put(d.getIdDetail(), d);
            return d;
        }
    }

    @Override
    public void deleteDetail(String idDetail) throws GatewayException {
        db.delay();
        synchronized (db) {
            DetailServis d = db.detailServis.get(idDetail);
            if (d == null) {
                throw new GatewayException("Detail servis tidak ditemukan.");
            }
            Servis s = db.servis.get(d.getIdServis());
            if (s.getStatus() == StatusServis.SELESAI || s.getStatus() == StatusServis.DIAMBIL) {
                throw new GatewayException("Detail tidak dapat dihapus karena servis sudah " + s.getStatus().getLabel().toLowerCase() + ".");
            }
            if (d.getIdBarang() != null) {
                Barang b = db.barang.get(d.getIdBarang());
                b.setStok(b.getStok() + d.getJumlah());
            }
            db.detailServis.remove(idDetail);
        }
    }

    @Override
    public void updateStatus(String idServis, StatusServis status) throws GatewayException {
        db.delay();
        synchronized (db) {
            Servis s = db.servis.get(idServis);
            if (s == null) {
                throw new GatewayException("Servis tidak ditemukan.");
            }
            if (status == StatusServis.DIAMBIL) {
                throw new GatewayException("Status 'Diambil' diisi otomatis saat pembayaran servis dilakukan.");
            }
            if (status.ordinal() != s.getStatus().ordinal() + 1) {
                throw new GatewayException("Status tidak dapat diubah dari " + s.getStatus().getLabel() + " ke " + status.getLabel() + ".");
            }
            if (status == StatusServis.SELESAI) {
                boolean adaDetail = db.detailServis.values().stream().anyMatch(d -> idServis.equals(d.getIdServis()));
                if (!adaDetail) {
                    throw new GatewayException("Tambahkan minimal satu layanan sebelum menandai servis selesai.");
                }
                s.setTanggalSelesai(LocalDate.now());
            }
            s.setStatus(status);
        }
    }

    @Override
    public long totalBiaya(String idServis) {
        db.delay();
        synchronized (db) {
            long total = 0;
            for (DetailServis d : db.detailServis.values()) {
                if (d.getIdServis().equals(idServis)) {
                    total += d.getSubtotal();
                }
            }
            return total;
        }
    }
}
