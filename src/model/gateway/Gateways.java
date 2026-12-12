package model.gateway;

import config.AppConfig;
import model.gateway.memory.MemoryGateways;

/**
 * Kumpulan seluruh gateway yang dipakai controller.
 *
 * <p>Untuk menyambungkan aplikasi ke application-tier, buat paket {@code model.gateway.remote}
 * berisi implementasi tiap interface (mis. {@code RemotePelangganGateway}) lalu
 * daftarkan pada {@link #create()} dengan mode {@code remote}. View dan Controller
 * tidak perlu diubah.</p>
 */
public final class Gateways {

    public final PelangganGateway pelanggan;
    public final PerangkatGateway perangkat;
    public final LayananGateway layanan;
    public final BarangGateway barang;
    public final SupplierGateway supplier;
    public final StokMasukGateway stokMasuk;
    public final TeknisiGateway teknisi;
    public final ServisGateway servis;
    public final PembayaranGateway pembayaran;
    public final PenjualanGateway penjualan;
    public final LaporanGateway laporan;

    public Gateways(PelangganGateway pelanggan, PerangkatGateway perangkat, LayananGateway layanan,
                    BarangGateway barang, SupplierGateway supplier, StokMasukGateway stokMasuk,
                    TeknisiGateway teknisi, ServisGateway servis, PembayaranGateway pembayaran,
                    PenjualanGateway penjualan, LaporanGateway laporan) {
        this.pelanggan = pelanggan;
        this.perangkat = perangkat;
        this.layanan = layanan;
        this.barang = barang;
        this.supplier = supplier;
        this.stokMasuk = stokMasuk;
        this.teknisi = teknisi;
        this.servis = servis;
        this.pembayaran = pembayaran;
        this.penjualan = penjualan;
        this.laporan = laporan;
    }

    /** Membuat gateway sesuai {@code gateway.mode} pada app.properties. */
    public static Gateways create() {
        String mode = AppConfig.gatewayMode();
        switch (mode) {
            case "memory":
                return MemoryGateways.create();
            case "remote":
                throw new IllegalStateException(
                        "Mode 'remote' belum diimplementasikan. Buat implementasi gateway ke application-tier "
                        + "(lihat README, bagian 'Menyambungkan ke application-tier').");
            default:
                throw new IllegalStateException("gateway.mode tidak dikenal: " + mode);
        }
    }
}
