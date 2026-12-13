# Craftek Computer — Client-Tier (Pola MVC)

Aplikasi desktop **Java Swing** untuk *Counter Laptop Craftek Computer*
(Sub Topik: Sistem Manajemen Servis Hp / Counter), bagian **client-tier dengan pola MVC**.
Proyek ini adalah proyek **VS Code Java** (`src/` + `lib/`), sama seperti kerangka repo.

## Cara menjalankan

**VS Code** (disarankan): pasang *Extension Pack for Java*, buka folder proyek ini, lalu
jalankan `src/App.java` (**Run** di atas `main`). Library di `lib/` otomatis terbaca lewat `.vscode/settings.json`.

**Terminal** (JDK 17+): `./run.sh` (Linux/macOS) atau `run.bat` (Windows).

Bawaan aplikasi memakai **data contoh di memori** (`gateway.mode=memory` di `app.properties`),
jadi seluruh tampilan dan alur kerja bisa dicoba tanpa server / MySQL.

## Struktur proyek (membentuk MVC)

```
Craftek-client-tier/
├── .vscode/settings.json
├── app.properties                  ← mode data, alamat application-tier & realtime
├── lib/                            ← FlatLaf, MigLayout, Gson
└── src/
    ├── App.java                    ← titik masuk (main)
    │
    ├── model/                      ══ M : MODEL ═════════════════════════════════
    │   ├── Pelanggan.java ... (12 entity sesuai tabel DDL) + 3 enum + ReportTable
    │   ├── table/                  ← TableModel untuk JTable (ListTableModel + 1 per entity)
    │   └── gateway/                ← akses data ke application-tier (interface)
    │       └── memory/             ← implementasi demo di memori + data contoh
    │
    ├── view/                       ══ V : VIEW ══════════════════════════════════
    │   ├── MainFrame.java          ← sidebar biru 6 menu + CardLayout + status bar
    │   ├── Page.java  Theme.java   ← daftar halaman, FlatLaf
    │   ├── component/              ← CrudPanel, FormGrid, PageTabs, ColorButton, DateField, PageHeader, dll
    │   └── page/                   ← 1 panel per sub-modul (+ Dashboard, Laporan)
    │
    ├── controller/                 ══ C : CONTROLLER ════════════════════════════
    │   ├── CrudController.java     ← controller CRUD generik
    │   ├── MainController.java     ← membuat View+Controller tiap halaman (lazy)
    │   └── Pelanggan..., Barang..., ProsesServis..., Pembayaran..., Penjualan..., Laporan..., Dashboard
    │
    ├── util/                       ← AsyncTask (SwingWorker), Validator, Format, Money, Json (Gson), ...
    └── config/AppConfig.java       ← membaca app.properties
```

### Arah ketergantungan

```
 VIEW  ──event──▶  CONTROLLER  ──panggil──▶  MODEL (gateway)  ──▶ application-tier
 VIEW  ◀─tampil──  CONTROLLER  ◀──hasil───   MODEL (entity, TableModel)
```
View hanya menampilkan dan meneruskan event (tanpa logika bisnis & akses data).
Controller memvalidasi input, memanggil gateway lewat `AsyncTask` (SwingWorker), lalu memperbarui view/model.

Contoh alur **Tambah Pelanggan**: `view/page/PelangganPanel` (klik *Tambah*) →
`controller/CrudController.tambah()` → `PelangganController.buildEntity()` (validasi) →
`model/gateway/PelangganGateway.create()` di background thread → hasil kembali ke EDT →
`model/table/PelangganTableModel.setRows()` memperbarui tabel.

## 6 menu sesuai laporan

| No | Menu | View (`view/page`) | Controller (`controller`) |
|----|------|--------------------|---------------------------|
| 1 | Data Pelanggan | `PelangganPanel`, `PerangkatPanel` | `PelangganController`, `PerangkatController` |
| 2 | Layanan | `LayananPanel` | `LayananController` |
| 3 | Stok | `BarangPanel`, `StokMasukPanel`, `SupplierPanel` | `BarangController`, `StokMasukController`, `SupplierController` |
| 4 | Servis | `PendaftaranServisPanel`, `ProsesServisPanel`, `TeknisiPanel` | `PendaftaranServisController`, `ProsesServisController`, `TeknisiController` |
| 5 | Pembayaran | `PembayaranServisPanel`, `PenjualanBarangPanel` | `PembayaranController`, `PenjualanController` |
| 6 | Laporan Riwayat | `LaporanPanel` (4 tab `ReportTabPanel`) | `LaporanController` |

Entity pada `model/` mengikuti 12 tabel DDL: `pelanggan, perangkat, teknisi, layanan, barang, supplier,
stok_masuk, servis, detail_servis, pembayaran, penjualan, detail_penjualan`.

## Pemakaian library di `lib/`

| Library | Dipakai di |
|---------|-----------|
| **FlatLaf** | `view/Theme.java` — look & feel modern, warna aksen, sudut membulat. Tema lain (mis. `FlatDarkLaf`, tema IntelliJ) cukup mengganti `FlatLightLaf.setup()`; warna kustom di `Theme` perlu disesuaikan bila memakai tema gelap. |
| **MigLayout** | `view/component/FormGrid`, `FormPanel`, `PageHeader`, `MainFrame` (sidebar), `view/page/DashboardPanel` (kartu 4/2/1 dan 3/2/1 kolom mengikuti lebar jendela) |
| **Gson** | `util/Json.java` — konversi entity ⇄ JSON (tanggal ISO), disiapkan untuk gateway `remote` |

## Menyambungkan ke application-tier

Controller hanya memakai interface di `model/gateway` (`PelangganGateway`, `ServisGateway`, ...).
1. Buat paket `model/gateway/remote` berisi implementasi tiap interface yang memanggil application-tier
   (alamat di `app.properties` → `app-tier.url`; pakai `util.Json` untuk JSON).
2. Daftarkan di `Gateways.create()` untuk mode `remote`, lalu ubah `gateway.mode=remote`.

View dan Controller **tidak perlu diubah**. Aturan bisnis yang kini disimulasikan di `model/gateway/memory`
(stok bertambah/berkurang, status servis hanya maju, status "Diambil" otomatis saat bayar, serial number unik,
larangan hapus data yang masih dipakai FK) seharusnya berada di Service/DAO application-tier.

## Pemetaan ke bagian laporan

| Bagian laporan | Lokasi |
|----------------|--------|
| (4) MVC di client-tier | `src/model`, `src/view`, `src/controller` |
| CRUD (sisi client) | `controller/CrudController` → `model/gateway/CrudGateway` |
| SwingWorker | `util/AsyncTask` (dipakai semua controller; indikator loading di `PageHeader`) |
| UI responsif (bonus) | `DashboardPanel` (jumlah kolom kartu mengikuti lebar jendela), MigLayout, `JSplitPane` |
| Report (bonus) | `LaporanController` + `ReportTabPanel` — 4 laporan + ekspor CSV (PDF/Jasper belum) |
| WebSocket realtime | belum disertakan; `app.properties` sudah memuat `realtime.url` |

Berkas yang representatif sebagai bukti kode MVC di laporan: Model → `model/Pelanggan.java`,
`model/table/PelangganTableModel.java`; View → `view/page/PelangganPanel.java`,
`view/component/CrudPanel.java`; Controller → `controller/CrudController.java`,
`controller/PelangganController.java`.

## Tampilan (mengikuti mockup laporan)
- **Sidebar** biru di kiri (6 menu; klik "CRAFTEK COMPUTER" untuk ke Beranda), **tab sub-modul** di bawah judul
  (mis. *Data Pelanggan | Data Perangkat*), pemasangannya oleh `MainController.register()` lewat `HasHeader` + `PageTabs`.
- Halaman CRUD: pencarian -> tabel **berpaginasi** (10 baris, tombol Prev/Next; logika halaman di `ListTableModel`)
  -> kotak **Form** abu-abu di bawah tabel dengan tombol Tambah / Ubah / Hapus / Bersihkan (`CrudPanel`, `FormGrid`, `ColorButton`).
- **Beranda**: 4 kartu statistik (servis hari ini, sedang dikerjakan, stok menipis, pendapatan hari ini) dihitung
  `DashboardController` lewat gateway, ditambah kartu "Menu utama" yang bisa diklik.

## Catatan
- Data contoh fiktif; mode `memory` menyimpan data hanya selama aplikasi berjalan.
- `gateway.latency.ms` (default 350) mensimulasikan waktu tunggu server agar efek SwingWorker terlihat; isi `0` untuk mematikan.
- Input tanggal berformat `dd-MM-yyyy`.
