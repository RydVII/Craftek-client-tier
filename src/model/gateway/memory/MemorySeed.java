package model.gateway.memory;

import model.Barang;
import model.DetailPenjualan;
import model.DetailServis;
import model.KategoriBarang;
import model.Layanan;
import model.MetodeBayar;
import model.Pelanggan;
import model.Pembayaran;
import model.Penjualan;
import model.Perangkat;
import model.Servis;
import model.StatusServis;
import model.StokMasuk;
import model.Supplier;
import model.Teknisi;
import java.time.LocalDate;

/** Data contoh (fiktif) untuk Counter Laptop Craftek Computer. */
final class MemorySeed {

    private MemorySeed() {
    }

    static void load(MemoryStore db) {
        LocalDate now = LocalDate.now();

        for (Pelanggan p : new Pelanggan[]{
            new Pelanggan("PLG001", "Rizky Ramadhan", "081234567801", "Jl. Raya Lohbener No. 12, Indramayu"),
            new Pelanggan("PLG002", "Siti Nurhaliza", "081234567802", "Jl. Jenderal Sudirman No. 45, Indramayu"),
            new Pelanggan("PLG003", "Fajar Nugroho", "081234567803", "Jl. MT Haryono No. 8, Indramayu"),
            new Pelanggan("PLG004", "Dewi Anggraini", "081234567804", "Desa Sindang RT 02/01, Indramayu"),
            new Pelanggan("PLG005", "Bagas Prakoso", "081234567805", "Jl. Gatot Subroto No. 21, Indramayu"),
            new Pelanggan("PLG006", "Nadia Putri", "081234567806", "Jl. Veteran No. 17, Indramayu"),
            new Pelanggan("PLG007", "Hendra Saputra", "081234567807", "Jl. Raya Jatibarang No. 90, Indramayu"),
            new Pelanggan("PLG008", "Maya Lestari", "081234567808", "Perum Bumi Asri Blok C3, Indramayu")}) {
            db.pelanggan.put(p.getIdPelanggan(), p);
        }

        for (Perangkat p : new Perangkat[]{
            new Perangkat("PRK001", "PLG001", "Asus", "VivoBook 14 A416", "SN-ASU-100234", 2022),
            new Perangkat("PRK002", "PLG002", "Lenovo", "IdeaPad Slim 3", "SN-LNV-220981", 2021),
            new Perangkat("PRK003", "PLG003", "HP", "Pavilion 14", "SN-HP-330145", 2020),
            new Perangkat("PRK004", "PLG004", "Acer", "Aspire 5", "SN-ACR-445522", 2022),
            new Perangkat("PRK005", "PLG005", "Dell", "Inspiron 15 3511", "SN-DLL-558830", 2021),
            new Perangkat("PRK006", "PLG006", "Asus", "TUF Gaming F15", "SN-ASU-667731", 2023),
            new Perangkat("PRK007", "PLG007", "Axioo", "MyBook 14", "SN-AXO-771209", 2022),
            new Perangkat("PRK008", "PLG001", "Lenovo", "ThinkPad E14", "SN-LNV-884420", 2019),
            new Perangkat("PRK009", "PLG008", "MSI", "Modern 14", "SN-MSI-991037", 2023)}) {
            db.perangkat.put(p.getIdPerangkat(), p);
        }

        for (Teknisi t : new Teknisi[]{
            new Teknisi("TKN001", "Andi Wijaya", "081300000001", "Hardware"),
            new Teknisi("TKN002", "Budi Hartono", "081300000002", "Software"),
            new Teknisi("TKN003", "Candra Kusuma", "081300000003", "Hardware & Upgrade"),
            new Teknisi("TKN004", "Dimas Prasetyo", "081300000004", "Software & Data Recovery")}) {
            db.teknisi.put(t.getIdTeknisi(), t);
        }

        for (Layanan l : new Layanan[]{
            new Layanan("LYN001", "Install Ulang Windows", "Software", 100000, 7),
            new Layanan("LYN002", "Pembersihan & Ganti Thermal Paste", "Maintenance", 120000, 14),
            new Layanan("LYN003", "Ganti Keyboard", "Hardware", 75000, 30),
            new Layanan("LYN004", "Ganti LCD", "Hardware", 150000, 30),
            new Layanan("LYN005", "Upgrade RAM", "Upgrade", 50000, 30),
            new Layanan("LYN006", "Upgrade SSD", "Upgrade", 75000, 30),
            new Layanan("LYN007", "Perbaikan Charger Port", "Hardware", 100000, 30),
            new Layanan("LYN008", "Recovery Data", "Software", 200000, 0),
            new Layanan("LYN009", "Ganti Baterai", "Hardware", 60000, 30)}) {
            db.layanan.put(l.getIdLayanan(), l);
        }

        for (Barang b : new Barang[]{
            new Barang("BRG001", "Laptop Asus VivoBook Go 14", KategoriBarang.LAPTOP, 6800000, 3, 1),
            new Barang("BRG002", "Laptop Lenovo IdeaPad 1", KategoriBarang.LAPTOP, 5900000, 2, 1),
            new Barang("BRG003", "SSD NVMe 256GB", KategoriBarang.SPAREPART, 450000, 15, 5),
            new Barang("BRG004", "SSD NVMe 512GB", KategoriBarang.SPAREPART, 720000, 10, 5),
            new Barang("BRG005", "RAM DDR4 8GB SODIMM", KategoriBarang.SPAREPART, 380000, 12, 5),
            new Barang("BRG006", "RAM DDR4 16GB SODIMM", KategoriBarang.SPAREPART, 690000, 6, 3),
            new Barang("BRG007", "Keyboard Laptop Asus", KategoriBarang.SPAREPART, 180000, 4, 4),
            new Barang("BRG008", "LCD 14 Inch Slim 30 Pin", KategoriBarang.SPAREPART, 850000, 3, 3),
            new Barang("BRG009", "Baterai Laptop Universal", KategoriBarang.SPAREPART, 320000, 7, 3),
            new Barang("BRG010", "Charger Laptop Universal 65W", KategoriBarang.AKSESORIS, 175000, 20, 8),
            new Barang("BRG011", "Mouse Wireless", KategoriBarang.AKSESORIS, 85000, 25, 10),
            new Barang("BRG012", "Tas Laptop 14 Inch", KategoriBarang.AKSESORIS, 120000, 2, 5)}) {
            db.barang.put(b.getIdBarang(), b);
        }

        for (Supplier s : new Supplier[]{
            new Supplier("SUP001", "PT Mitra Komputer Nusantara", "081311110001", "Jl. Mangga Dua Raya No. 10, Jakarta"),
            new Supplier("SUP002", "CV Sinar Laptop Jaya", "081311110002", "Jl. Cihampelas No. 55, Bandung"),
            new Supplier("SUP003", "Toko Sparepart Cirebon", "081311110003", "Jl. Karanggetas No. 7, Cirebon"),
            new Supplier("SUP004", "PT Digital Aksesoris Indonesia", "081311110004", "Jl. Glodok Plaza Blok B2, Jakarta")}) {
            db.supplier.put(s.getIdSupplier(), s);
        }

        for (StokMasuk s : new StokMasuk[]{
            new StokMasuk("SM0001", "SUP001", "BRG003", now.minusDays(25), 20, 380000),
            new StokMasuk("SM0002", "SUP001", "BRG004", now.minusDays(25), 15, 620000),
            new StokMasuk("SM0003", "SUP002", "BRG005", now.minusDays(22), 15, 320000),
            new StokMasuk("SM0004", "SUP002", "BRG006", now.minusDays(22), 8, 590000),
            new StokMasuk("SM0005", "SUP003", "BRG007", now.minusDays(18), 6, 140000),
            new StokMasuk("SM0006", "SUP003", "BRG008", now.minusDays(18), 5, 700000),
            new StokMasuk("SM0007", "SUP004", "BRG010", now.minusDays(10), 30, 130000),
            new StokMasuk("SM0008", "SUP004", "BRG011", now.minusDays(10), 30, 60000)}) {
            db.stokMasuk.put(s.getIdStokMasuk(), s);
        }

        for (Servis s : new Servis[]{
            new Servis("SRV0001", "PRK001", "TKN002", now.minusDays(20), now.minusDays(19), "Windows error, sering blue screen", StatusServis.DIAMBIL),
            new Servis("SRV0002", "PRK002", "TKN003", now.minusDays(18), now.minusDays(16), "Keyboard beberapa tombol tidak berfungsi", StatusServis.DIAMBIL),
            new Servis("SRV0003", "PRK003", "TKN003", now.minusDays(14), now.minusDays(12), "Laptop lemot, ingin upgrade SSD dan RAM", StatusServis.DIAMBIL),
            new Servis("SRV0004", "PRK004", "TKN001", now.minusDays(9), now.minusDays(7), "Layar retak setelah terjatuh", StatusServis.DIAMBIL),
            new Servis("SRV0005", "PRK005", "TKN001", now.minusDays(6), now.minusDays(4), "Laptop panas dan kipas berisik", StatusServis.SELESAI),
            new Servis("SRV0006", "PRK006", "TKN002", now.minusDays(3), now.minusDays(1), "Charger tidak mengisi, baterai cepat habis", StatusServis.SELESAI),
            new Servis("SRV0007", "PRK007", "TKN004", now.minusDays(2), null, "Data hilang, tidak bisa booting", StatusServis.DIKERJAKAN),
            new Servis("SRV0008", "PRK008", "TKN003", now.minusDays(1), null, "Upgrade RAM dan SSD", StatusServis.DIKERJAKAN),
            new Servis("SRV0009", "PRK009", "TKN002", now, null, "Ingin install ulang Windows 11", StatusServis.MENUNGGU)}) {
            db.servis.put(s.getIdServis(), s);
        }

        for (DetailServis d : new DetailServis[]{
            new DetailServis("DS00001", "SRV0001", "LYN001", null, 1, 100000),
            new DetailServis("DS00002", "SRV0002", "LYN003", "BRG007", 1, 255000),
            new DetailServis("DS00003", "SRV0003", "LYN006", "BRG004", 1, 795000),
            new DetailServis("DS00004", "SRV0003", "LYN005", "BRG005", 1, 430000),
            new DetailServis("DS00005", "SRV0004", "LYN004", "BRG008", 1, 1000000),
            new DetailServis("DS00006", "SRV0005", "LYN002", null, 1, 120000),
            new DetailServis("DS00007", "SRV0006", "LYN007", null, 1, 100000),
            new DetailServis("DS00008", "SRV0006", "LYN009", "BRG009", 1, 380000),
            new DetailServis("DS00009", "SRV0007", "LYN008", null, 1, 200000),
            new DetailServis("DS00010", "SRV0008", "LYN006", "BRG003", 1, 525000),
            new DetailServis("DS00011", "SRV0008", "LYN005", "BRG005", 1, 430000)}) {
            db.detailServis.put(d.getIdDetail(), d);
        }

        for (Pembayaran p : new Pembayaran[]{
            new Pembayaran("PAY0001", "SRV0001", now.minusDays(19), 100000, MetodeBayar.TUNAI),
            new Pembayaran("PAY0002", "SRV0002", now.minusDays(16), 255000, MetodeBayar.TRANSFER),
            new Pembayaran("PAY0003", "SRV0003", now.minusDays(12), 1225000, MetodeBayar.QRIS),
            new Pembayaran("PAY0004", "SRV0004", now.minusDays(7), 1000000, MetodeBayar.TUNAI)}) {
            db.pembayaran.put(p.getIdPembayaran(), p);
        }

        for (Penjualan p : new Penjualan[]{
            new Penjualan("PJL0001", "PLG002", now.minusDays(8), 175000, MetodeBayar.TUNAI),
            new Penjualan("PJL0002", null, now.minusDays(6), 255000, MetodeBayar.TUNAI),
            new Penjualan("PJL0003", "PLG005", now.minusDays(4), 895000, MetodeBayar.QRIS),
            new Penjualan("PJL0004", null, now.minusDays(2), 120000, MetodeBayar.TUNAI)}) {
            db.penjualan.put(p.getIdPenjualan(), p);
        }

        for (DetailPenjualan d : new DetailPenjualan[]{
            new DetailPenjualan("DPJ00001", "PJL0001", "BRG010", 1, 175000, 175000),
            new DetailPenjualan("DPJ00002", "PJL0002", "BRG011", 3, 85000, 255000),
            new DetailPenjualan("DPJ00003", "PJL0003", "BRG004", 1, 720000, 720000),
            new DetailPenjualan("DPJ00004", "PJL0003", "BRG010", 1, 175000, 175000),
            new DetailPenjualan("DPJ00005", "PJL0004", "BRG012", 1, 120000, 120000)}) {
            db.detailPenjualan.put(d.getIdDetailPenjualan(), d);
        }
    }
}
