package view;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Daftar halaman (sub-modul) dan pengelompokannya ke 6 menu utama.
 * Sesuai pembagian modul pada laporan:
 * 1 Data Pelanggan, 2 Layanan, 3 Stok, 4 Servis, 5 Pembayaran, 6 Laporan Riwayat.
 */
public enum Page {
    BERANDA("Beranda", null, "beranda"),

    PELANGGAN("Data Pelanggan", "Data Pelanggan", "pelanggan"),
    PERANGKAT("Data Perangkat", "Data Pelanggan", "perangkat"),

    LAYANAN("Daftar Layanan", "Layanan", "layanan"),

    BARANG("Barang", "Stok", "barang"),
    STOK_MASUK("Stok Masuk", "Stok", "stok-masuk"),
    SUPPLIER("Supplier", "Stok", "supplier"),

    PENDAFTARAN_SERVIS("Pendaftaran Servis", "Servis", "pendaftaran-servis"),
    PROSES_SERVIS("Proses Servis", "Servis", "proses-servis"),
    TEKNISI("Teknisi", "Servis", "teknisi"),

    PEMBAYARAN_SERVIS("Pembayaran Servis", "Pembayaran", "pembayaran-servis"),
    PENJUALAN_BARANG("Penjualan Barang", "Pembayaran", "penjualan-barang"),

    LAPORAN_SERVIS("Riwayat Servis", "Laporan Riwayat", "laporan"),
    LAPORAN_PENJUALAN("Riwayat Penjualan", "Laporan Riwayat", "laporan"),
    LAPORAN_PENDAPATAN("Pendapatan", "Laporan Riwayat", "laporan"),
    LAPORAN_STOK("Riwayat Stok", "Laporan Riwayat", "laporan");

    private final String title;
    private final String group;
    private final String cardKey;

    Page(String title, String group, String cardKey) {
        this.title = title;
        this.group = group;
        this.cardKey = cardKey;
    }

    public String getTitle() {
        return title;
    }

    /** Nama menu utama; null untuk Beranda. */
    public String getGroup() {
        return group;
    }

    /** Kunci kartu pada CardLayout (halaman Laporan dipakai bersama oleh 4 sub-modul). */
    public String getCardKey() {
        return cardKey;
    }

    /** Urutan menu utama sesuai nomor modul. */
    public static List<String> groups() {
        Set<String> result = new LinkedHashSet<>();
        for (Page p : values()) {
            if (p.group != null) {
                result.add(p.group);
            }
        }
        return new ArrayList<>(result);
    }

    /** Halaman pertama pada satu menu utama (yang dibuka saat item sidebar diklik). */
    public static Page first(String group) {
        for (Page p : values()) {
            if (group.equals(p.group)) {
                return p;
            }
        }
        throw new IllegalArgumentException("Menu tidak dikenal: " + group);
    }

    public static List<Page> inGroup(String group) {
        List<Page> result = new ArrayList<>();
        for (Page p : values()) {
            if (group.equals(p.group)) {
                result.add(p);
            }
        }
        return result;
    }
}
