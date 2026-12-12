package model.gateway.memory;

import model.gateway.GatewayException;
import model.gateway.PembayaranGateway;
import model.gateway.PenjualanGateway;
import model.Barang;
import model.DetailPenjualan;
import model.MetodeBayar;
import model.Pembayaran;
import model.Penjualan;
import model.Servis;
import model.StatusServis;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Gateway transaksi: pembayaran servis dan penjualan barang. */
final class MemoryTransaksiGateways {

    private MemoryTransaksiGateways() {
    }

    // ------------------------------------------------------------------ Pembayaran servis
    static final class Pembayarans implements PembayaranGateway {
        private final MemoryStore db = MemoryStore.get();

        @Override
        public List<Pembayaran> findAll() {
            db.delay();
            synchronized (db) {
                return new ArrayList<>(db.pembayaran.values());
            }
        }

        @Override
        public List<Servis> findServisBelumBayar() {
            db.delay();
            synchronized (db) {
                List<Servis> result = new ArrayList<>();
                for (Servis s : db.servis.values()) {
                    if (s.getStatus() == StatusServis.SELESAI && !sudahDibayar(s.getIdServis())) {
                        result.add(s);
                    }
                }
                return result;
            }
        }

        private boolean sudahDibayar(String idServis) {
            return db.pembayaran.values().stream().anyMatch(p -> p.getIdServis().equals(idServis));
        }

        private long tagihan(String idServis) {
            return db.detailServis.values().stream()
                    .filter(d -> d.getIdServis().equals(idServis)).mapToLong(d -> d.getSubtotal()).sum();
        }

        @Override
        public long totalTagihan(String idServis) {
            db.delay();
            synchronized (db) {
                return tagihan(idServis);
            }
        }

        @Override
        public Pembayaran bayar(String idServis, MetodeBayar metode) throws GatewayException {
            db.delay();
            synchronized (db) {
                Servis s = db.servis.get(idServis);
                if (s == null) {
                    throw new GatewayException("Servis tidak ditemukan.");
                }
                if (s.getStatus() != StatusServis.SELESAI) {
                    throw new GatewayException("Servis belum selesai atau sudah dibayar.");
                }
                if (sudahDibayar(idServis)) {
                    throw new GatewayException("Servis ini sudah dibayar.");
                }
                long total = tagihan(idServis);
                if (total <= 0) {
                    throw new GatewayException("Tagihan servis masih Rp 0.");
                }
                Pembayaran p = new Pembayaran(MemoryStore.nextId(db.pembayaran, "PAY", 4), idServis,
                        LocalDate.now(), (int) total, metode);
                db.pembayaran.put(p.getIdPembayaran(), p);
                s.setStatus(StatusServis.DIAMBIL);
                return p;
            }
        }

        @Override
        public void batalkan(String idPembayaran) throws GatewayException {
            db.delay();
            synchronized (db) {
                Pembayaran p = db.pembayaran.remove(idPembayaran);
                if (p == null) {
                    throw new GatewayException("Data pembayaran tidak ditemukan.");
                }
                Servis s = db.servis.get(p.getIdServis());
                if (s != null) {
                    s.setStatus(StatusServis.SELESAI);
                }
            }
        }
    }

    // ------------------------------------------------------------------ Penjualan barang
    static final class Penjualans implements PenjualanGateway {
        private final MemoryStore db = MemoryStore.get();

        @Override
        public List<Penjualan> findAll() {
            db.delay();
            synchronized (db) {
                return new ArrayList<>(db.penjualan.values());
            }
        }

        @Override
        public List<DetailPenjualan> detailOf(String idPenjualan) {
            db.delay();
            synchronized (db) {
                List<DetailPenjualan> result = new ArrayList<>();
                for (DetailPenjualan d : db.detailPenjualan.values()) {
                    if (d.getIdPenjualan().equals(idPenjualan)) {
                        result.add(d);
                    }
                }
                return result;
            }
        }

        @Override
        public Penjualan simpan(Penjualan penjualan, List<DetailPenjualan> items) throws GatewayException {
            db.delay();
            synchronized (db) {
                if (items == null || items.isEmpty()) {
                    throw new GatewayException("Keranjang penjualan masih kosong.");
                }
                if (penjualan.getIdPelanggan() != null && !db.pelanggan.containsKey(penjualan.getIdPelanggan())) {
                    throw new GatewayException("Pelanggan tidak ditemukan.");
                }
                // validasi stok per barang (agregat)
                Map<String, Integer> kebutuhan = new HashMap<>();
                for (DetailPenjualan d : items) {
                    Barang b = db.barang.get(d.getIdBarang());
                    if (b == null) {
                        throw new GatewayException("Barang " + d.getIdBarang() + " tidak ditemukan.");
                    }
                    if (d.getJumlah() <= 0) {
                        throw new GatewayException("Jumlah " + b.getNamaBarang() + " harus lebih dari 0.");
                    }
                    kebutuhan.merge(d.getIdBarang(), d.getJumlah(), Integer::sum);
                }
                for (Map.Entry<String, Integer> e : kebutuhan.entrySet()) {
                    Barang b = db.barang.get(e.getKey());
                    if (b.getStok() < e.getValue()) {
                        throw new GatewayException("Stok " + b.getNamaBarang() + " tidak cukup (tersisa " + b.getStok() + ").");
                    }
                }
                String idPenjualan = MemoryStore.nextId(db.penjualan, "PJL", 4);
                long total = 0;
                for (DetailPenjualan d : items) {
                    Barang b = db.barang.get(d.getIdBarang());
                    b.setStok(b.getStok() - d.getJumlah());
                    DetailPenjualan baru = new DetailPenjualan(MemoryStore.nextId(db.detailPenjualan, "DPJ", 5),
                            idPenjualan, d.getIdBarang(), d.getJumlah(), b.getHarga(), b.getHarga() * d.getJumlah());
                    db.detailPenjualan.put(baru.getIdDetailPenjualan(), baru);
                    total += baru.getSubtotal();
                }
                Penjualan hasil = new Penjualan(idPenjualan, penjualan.getIdPelanggan(),
                        penjualan.getTanggal() == null ? LocalDate.now() : penjualan.getTanggal(),
                        (int) total, penjualan.getMetode());
                db.penjualan.put(idPenjualan, hasil);
                return hasil;
            }
        }

        @Override
        public void batalkan(String idPenjualan) throws GatewayException {
            db.delay();
            synchronized (db) {
                if (db.penjualan.remove(idPenjualan) == null) {
                    throw new GatewayException("Data penjualan tidak ditemukan.");
                }
                db.detailPenjualan.values().removeIf(d -> {
                    if (d.getIdPenjualan().equals(idPenjualan)) {
                        Barang b = db.barang.get(d.getIdBarang());
                        if (b != null) {
                            b.setStok(b.getStok() + d.getJumlah());
                        }
                        return true;
                    }
                    return false;
                });
            }
        }
    }
}
