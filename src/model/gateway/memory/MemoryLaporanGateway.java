package model.gateway.memory;

import model.gateway.GatewayException;
import model.gateway.LaporanGateway;
import model.Penjualan;
import model.Pembayaran;
import model.Perangkat;
import model.ReportTable;
import model.Servis;
import model.StokMasuk;
import util.Format;
import util.Money;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Laporan riwayat: Servis, Penjualan, Pendapatan, dan Stok. */
final class MemoryLaporanGateway implements LaporanGateway {

    private final MemoryStore db = MemoryStore.get();

    private static boolean inRange(LocalDate d, LocalDate dari, LocalDate sampai) {
        return d != null && !d.isBefore(dari) && !d.isAfter(sampai);
    }

    private static void cek(LocalDate dari, LocalDate sampai) throws GatewayException {
        if (dari == null || sampai == null) {
            throw new GatewayException("Rentang tanggal wajib diisi.");
        }
        if (sampai.isBefore(dari)) {
            throw new GatewayException("Tanggal 'sampai' tidak boleh sebelum tanggal 'dari'.");
        }
    }

    @Override
    public ReportTable riwayatServis(LocalDate dari, LocalDate sampai) throws GatewayException {
        db.delay();
        cek(dari, sampai);
        synchronized (db) {
            List<Object[]> rows = new ArrayList<>();
            long total = 0;
            for (Servis s : db.servis.values()) {
                if (!inRange(s.getTanggalMasuk(), dari, sampai)) {
                    continue;
                }
                Perangkat p = db.perangkat.get(s.getIdPerangkat());
                String pelanggan = p == null ? "-" : db.pelanggan.get(p.getIdPelanggan()).getNama();
                String perangkat = p == null ? "-" : p.getMerk() + " " + p.getTipe();
                long biaya = db.detailServis.values().stream()
                        .filter(d -> d.getIdServis().equals(s.getIdServis())).mapToLong(d -> d.getSubtotal()).sum();
                total += biaya;
                rows.add(new Object[]{s.getIdServis(), s.getTanggalMasuk(), s.getTanggalSelesai(), pelanggan, perangkat,
                    db.teknisi.get(s.getIdTeknisi()).getNama(), s.getStatus().getLabel(), Money.of(biaya)});
            }
            return new ReportTable(new String[]{"ID Servis", "Tgl Masuk", "Tgl Selesai", "Pelanggan", "Perangkat",
                "Teknisi", "Status", "Total Biaya"}, rows,
                "Jumlah servis: " + rows.size() + "   |   Total biaya: " + Format.rupiah(total));
        }
    }

    @Override
    public ReportTable riwayatPenjualan(LocalDate dari, LocalDate sampai) throws GatewayException {
        db.delay();
        cek(dari, sampai);
        synchronized (db) {
            List<Object[]> rows = new ArrayList<>();
            long total = 0;
            for (Penjualan p : db.penjualan.values()) {
                if (!inRange(p.getTanggal(), dari, sampai)) {
                    continue;
                }
                int item = db.detailPenjualan.values().stream()
                        .filter(d -> d.getIdPenjualan().equals(p.getIdPenjualan())).mapToInt(d -> d.getJumlah()).sum();
                String pelanggan = p.getIdPelanggan() == null ? "Umum" : db.pelanggan.get(p.getIdPelanggan()).getNama();
                total += p.getTotal();
                rows.add(new Object[]{p.getIdPenjualan(), p.getTanggal(), pelanggan, item, p.getMetode().getLabel(), Money.of(p.getTotal())});
            }
            return new ReportTable(new String[]{"ID Penjualan", "Tanggal", "Pelanggan", "Jumlah Item", "Metode", "Total"}, rows,
                    "Jumlah transaksi: " + rows.size() + "   |   Total penjualan: " + Format.rupiah(total));
        }
    }

    @Override
    public ReportTable pendapatan(LocalDate dari, LocalDate sampai) throws GatewayException {
        db.delay();
        cek(dari, sampai);
        synchronized (db) {
            Map<LocalDate, long[]> harian = new TreeMap<>();
            for (Pembayaran p : db.pembayaran.values()) {
                if (inRange(p.getTanggalBayar(), dari, sampai)) {
                    harian.computeIfAbsent(p.getTanggalBayar(), k -> new long[2])[0] += p.getTotal();
                }
            }
            for (Penjualan p : db.penjualan.values()) {
                if (inRange(p.getTanggal(), dari, sampai)) {
                    harian.computeIfAbsent(p.getTanggal(), k -> new long[2])[1] += p.getTotal();
                }
            }
            List<Object[]> rows = new ArrayList<>();
            long servis = 0;
            long jual = 0;
            for (Map.Entry<LocalDate, long[]> e : harian.entrySet()) {
                servis += e.getValue()[0];
                jual += e.getValue()[1];
                rows.add(new Object[]{e.getKey(), Money.of(e.getValue()[0]), Money.of(e.getValue()[1]),
                    Money.of(e.getValue()[0] + e.getValue()[1])});
            }
            return new ReportTable(new String[]{"Tanggal", "Pendapatan Servis", "Pendapatan Penjualan", "Total"}, rows,
                    "Servis: " + Format.rupiah(servis) + "   |   Penjualan: " + Format.rupiah(jual)
                    + "   |   TOTAL PENDAPATAN: " + Format.rupiah(servis + jual));
        }
    }

    @Override
    public ReportTable riwayatStok(LocalDate dari, LocalDate sampai) throws GatewayException {
        db.delay();
        cek(dari, sampai);
        synchronized (db) {
            List<Object[]> rows = new ArrayList<>();
            long total = 0;
            for (StokMasuk s : db.stokMasuk.values()) {
                if (!inRange(s.getTanggal(), dari, sampai)) {
                    continue;
                }
                long nilai = (long) s.getJumlah() * s.getHargaBeli();
                total += nilai;
                rows.add(new Object[]{s.getIdStokMasuk(), s.getTanggal(), db.supplier.get(s.getIdSupplier()).getNamaSupplier(),
                    db.barang.get(s.getIdBarang()).getNamaBarang(), s.getJumlah(), Money.of(s.getHargaBeli()), Money.of(nilai)});
            }
            return new ReportTable(new String[]{"ID Stok Masuk", "Tanggal", "Supplier", "Barang", "Jumlah", "Harga Beli", "Total"}, rows,
                    "Jumlah transaksi: " + rows.size() + "   |   Total pembelian stok: " + Format.rupiah(total));
        }
    }
}
