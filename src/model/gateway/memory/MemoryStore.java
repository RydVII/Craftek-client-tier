package model.gateway.memory;

import config.AppConfig;
import model.Barang;
import model.DetailPenjualan;
import model.DetailServis;
import model.Layanan;
import model.Pelanggan;
import model.Pembayaran;
import model.Penjualan;
import model.Perangkat;
import model.Servis;
import model.StokMasuk;
import model.Supplier;
import model.Teknisi;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * "Database" di memori yang menggantikan application-tier + data-tier selama demo UI.
 * Seluruh akses gateway disinkronkan pada objek store ini.
 */
final class MemoryStore {

    private static final MemoryStore INSTANCE = new MemoryStore();

    final Map<String, Pelanggan> pelanggan = new LinkedHashMap<>();
    final Map<String, Perangkat> perangkat = new LinkedHashMap<>();
    final Map<String, Teknisi> teknisi = new LinkedHashMap<>();
    final Map<String, Layanan> layanan = new LinkedHashMap<>();
    final Map<String, Barang> barang = new LinkedHashMap<>();
    final Map<String, Supplier> supplier = new LinkedHashMap<>();
    final Map<String, StokMasuk> stokMasuk = new LinkedHashMap<>();
    final Map<String, Servis> servis = new LinkedHashMap<>();
    final Map<String, DetailServis> detailServis = new LinkedHashMap<>();
    final Map<String, Pembayaran> pembayaran = new LinkedHashMap<>();
    final Map<String, Penjualan> penjualan = new LinkedHashMap<>();
    final Map<String, DetailPenjualan> detailPenjualan = new LinkedHashMap<>();

    private final int latencyMs = AppConfig.latencyMs();

    private MemoryStore() {
        MemorySeed.load(this);
    }

    static MemoryStore get() {
        return INSTANCE;
    }

    /** Simulasi latensi jaringan; dipanggil di background thread (bukan di EDT). */
    void delay() {
        if (latencyMs > 0) {
            try {
                Thread.sleep(latencyMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Membuat ID berikutnya, mis. prefix "PLG", 3 digit -> PLG009. */
    static String nextId(Map<String, ?> table, String prefix, int digits) {
        int max = 0;
        for (String key : table.keySet()) {
            try {
                max = Math.max(max, Integer.parseInt(key.substring(prefix.length())));
            } catch (NumberFormatException | IndexOutOfBoundsException ignored) {
                // abaikan ID dengan format lain
            }
        }
        return prefix + String.format("%0" + digits + "d", max + 1);
    }
}
