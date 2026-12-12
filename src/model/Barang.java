package model;

/** Entity untuk tabel barang (Model pada pola MVC). */
public class Barang implements Identifiable {

    private String idBarang;
    private String namaBarang;
    private KategoriBarang kategori;
    private int harga;
    private int stok;
    private int stokMinimum;

    public Barang() {
    }

    public Barang(String idBarang, String namaBarang, KategoriBarang kategori, int harga, int stok, int stokMinimum) {
        this.idBarang = idBarang;
        this.namaBarang = namaBarang;
        this.kategori = kategori;
        this.harga = harga;
        this.stok = stok;
        this.stokMinimum = stokMinimum;
    }

    public String getIdBarang() {
        return idBarang;
    }

    public void setIdBarang(String idBarang) {
        this.idBarang = idBarang;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public void setNamaBarang(String namaBarang) {
        this.namaBarang = namaBarang;
    }

    public KategoriBarang getKategori() {
        return kategori;
    }

    public void setKategori(KategoriBarang kategori) {
        this.kategori = kategori;
    }

    public int getHarga() {
        return harga;
    }

    public void setHarga(int harga) {
        this.harga = harga;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    public int getStokMinimum() {
        return stokMinimum;
    }

    public void setStokMinimum(int stokMinimum) {
        this.stokMinimum = stokMinimum;
    }

    @Override
    public String getId() {
        return idBarang;
    }

    @Override
    public void setId(String id) {
        this.idBarang = id;
    }

    @Override
    public String toString() {
        return idBarang + " - " + namaBarang;
    }
}
