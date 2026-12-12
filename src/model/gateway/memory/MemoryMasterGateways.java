package model.gateway.memory;

import model.gateway.BarangGateway;
import model.gateway.GatewayException;
import model.gateway.LayananGateway;
import model.gateway.PelangganGateway;
import model.gateway.PerangkatGateway;
import model.gateway.SupplierGateway;
import model.gateway.TeknisiGateway;
import model.Barang;
import model.Layanan;
import model.Pelanggan;
import model.Perangkat;
import model.Supplier;
import model.Teknisi;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Implementasi gateway data master (Pelanggan, Perangkat, Layanan, Barang, Supplier, Teknisi). */
final class MemoryMasterGateways {

    private MemoryMasterGateways() {
    }

    // ------------------------------------------------------------------ Pelanggan
    static final class Pelanggans extends MemoryCrudGateway<Pelanggan> implements PelangganGateway {
        @Override protected Map<String, Pelanggan> table() { return db.pelanggan; }
        @Override protected String prefix() { return "PLG"; }
        @Override protected int digits() { return 3; }

        @Override
        protected boolean matches(Pelanggan p, String kw) {
            return has(p.getIdPelanggan(), kw) || has(p.getNama(), kw) || has(p.getNoHp(), kw) || has(p.getAlamat(), kw);
        }

        @Override
        protected void checkDelete(String id) throws GatewayException {
            if (db.perangkat.values().stream().anyMatch(p -> id.equals(p.getIdPelanggan()))) {
                throw new GatewayException("Pelanggan tidak dapat dihapus karena masih memiliki data perangkat.");
            }
            if (db.penjualan.values().stream().anyMatch(p -> id.equals(p.getIdPelanggan()))) {
                throw new GatewayException("Pelanggan tidak dapat dihapus karena sudah tercatat pada penjualan.");
            }
        }
    }

    // ------------------------------------------------------------------ Perangkat
    static final class Perangkats extends MemoryCrudGateway<Perangkat> implements PerangkatGateway {
        @Override protected Map<String, Perangkat> table() { return db.perangkat; }
        @Override protected String prefix() { return "PRK"; }
        @Override protected int digits() { return 3; }

        @Override
        protected boolean matches(Perangkat p, String kw) {
            return has(p.getIdPerangkat(), kw) || has(p.getMerk(), kw) || has(p.getTipe(), kw)
                    || has(p.getSerialNumber(), kw)
                    || has(db.pelanggan.containsKey(p.getIdPelanggan()) ? db.pelanggan.get(p.getIdPelanggan()).getNama() : null, kw);
        }

        @Override
        protected void validate(Perangkat p, boolean isNew) throws GatewayException {
            if (!db.pelanggan.containsKey(p.getIdPelanggan())) {
                throw new GatewayException("Pelanggan pemilik perangkat tidak ditemukan.");
            }
            boolean serialDipakai = db.perangkat.values().stream()
                    .anyMatch(x -> x.getSerialNumber().equalsIgnoreCase(p.getSerialNumber())
                            && !x.getIdPerangkat().equals(p.getIdPerangkat()));
            if (serialDipakai) {
                throw new GatewayException("Serial number " + p.getSerialNumber() + " sudah terdaftar pada perangkat lain.");
            }
        }

        @Override
        protected void checkDelete(String id) throws GatewayException {
            if (db.servis.values().stream().anyMatch(s -> id.equals(s.getIdPerangkat()))) {
                throw new GatewayException("Perangkat tidak dapat dihapus karena sudah memiliki riwayat servis.");
            }
        }

        @Override
        public List<Perangkat> findByPelanggan(String idPelanggan) {
            db.delay();
            synchronized (db) {
                List<Perangkat> result = new ArrayList<>();
                for (Perangkat p : db.perangkat.values()) {
                    if (p.getIdPelanggan().equals(idPelanggan)) {
                        result.add(p);
                    }
                }
                return result;
            }
        }
    }

    // ------------------------------------------------------------------ Layanan
    static final class Layanans extends MemoryCrudGateway<Layanan> implements LayananGateway {
        @Override protected Map<String, Layanan> table() { return db.layanan; }
        @Override protected String prefix() { return "LYN"; }
        @Override protected int digits() { return 3; }

        @Override
        protected boolean matches(Layanan l, String kw) {
            return has(l.getIdLayanan(), kw) || has(l.getNamaLayanan(), kw) || has(l.getKategori(), kw);
        }

        @Override
        protected void checkDelete(String id) throws GatewayException {
            if (db.detailServis.values().stream().anyMatch(d -> id.equals(d.getIdLayanan()))) {
                throw new GatewayException("Layanan tidak dapat dihapus karena sudah dipakai pada detail servis.");
            }
        }
    }

    // ------------------------------------------------------------------ Barang
    static final class Barangs extends MemoryCrudGateway<Barang> implements BarangGateway {
        @Override protected Map<String, Barang> table() { return db.barang; }
        @Override protected String prefix() { return "BRG"; }
        @Override protected int digits() { return 3; }

        @Override
        protected boolean matches(Barang b, String kw) {
            return has(b.getIdBarang(), kw) || has(b.getNamaBarang(), kw) || has(b.getKategori().getLabel(), kw);
        }

        @Override
        protected void checkDelete(String id) throws GatewayException {
            boolean dipakai = db.stokMasuk.values().stream().anyMatch(s -> id.equals(s.getIdBarang()))
                    || db.detailServis.values().stream().anyMatch(d -> id.equals(d.getIdBarang()))
                    || db.detailPenjualan.values().stream().anyMatch(d -> id.equals(d.getIdBarang()));
            if (dipakai) {
                throw new GatewayException("Barang tidak dapat dihapus karena sudah dipakai pada transaksi / stok masuk.");
            }
        }

        @Override
        public List<Barang> findStokMenipis() {
            db.delay();
            synchronized (db) {
                List<Barang> result = new ArrayList<>();
                for (Barang b : db.barang.values()) {
                    if (b.getStok() <= b.getStokMinimum()) {
                        result.add(b);
                    }
                }
                return result;
            }
        }
    }

    // ------------------------------------------------------------------ Supplier
    static final class Suppliers extends MemoryCrudGateway<Supplier> implements SupplierGateway {
        @Override protected Map<String, Supplier> table() { return db.supplier; }
        @Override protected String prefix() { return "SUP"; }
        @Override protected int digits() { return 3; }

        @Override
        protected boolean matches(Supplier s, String kw) {
            return has(s.getIdSupplier(), kw) || has(s.getNamaSupplier(), kw) || has(s.getNoHp(), kw) || has(s.getAlamat(), kw);
        }

        @Override
        protected void checkDelete(String id) throws GatewayException {
            if (db.stokMasuk.values().stream().anyMatch(s -> id.equals(s.getIdSupplier()))) {
                throw new GatewayException("Supplier tidak dapat dihapus karena sudah memiliki riwayat stok masuk.");
            }
        }
    }

    // ------------------------------------------------------------------ Teknisi
    static final class Teknisis extends MemoryCrudGateway<Teknisi> implements TeknisiGateway {
        @Override protected Map<String, Teknisi> table() { return db.teknisi; }
        @Override protected String prefix() { return "TKN"; }
        @Override protected int digits() { return 3; }

        @Override
        protected boolean matches(Teknisi t, String kw) {
            return has(t.getIdTeknisi(), kw) || has(t.getNama(), kw) || has(t.getNoHp(), kw) || has(t.getSpesialisasi(), kw);
        }

        @Override
        protected void checkDelete(String id) throws GatewayException {
            if (db.servis.values().stream().anyMatch(s -> id.equals(s.getIdTeknisi()))) {
                throw new GatewayException("Teknisi tidak dapat dihapus karena sudah menangani servis.");
            }
        }
    }
}
