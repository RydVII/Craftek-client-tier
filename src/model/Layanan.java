package model;

/** Entity untuk tabel layanan (Model pada pola MVC). */
public class Layanan implements Identifiable {

    private String idLayanan;
    private String namaLayanan;
    private String kategori;
    private int biayaJasa;
    private int garansiHari;

    public Layanan() {
    }

    public Layanan(String idLayanan, String namaLayanan, String kategori, int biayaJasa, int garansiHari) {
        this.idLayanan = idLayanan;
        this.namaLayanan = namaLayanan;
        this.kategori = kategori;
        this.biayaJasa = biayaJasa;
        this.garansiHari = garansiHari;
    }

    public String getIdLayanan() {
        return idLayanan;
    }

    public void setIdLayanan(String idLayanan) {
        this.idLayanan = idLayanan;
    }

    public String getNamaLayanan() {
        return namaLayanan;
    }

    public void setNamaLayanan(String namaLayanan) {
        this.namaLayanan = namaLayanan;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public int getBiayaJasa() {
        return biayaJasa;
    }

    public void setBiayaJasa(int biayaJasa) {
        this.biayaJasa = biayaJasa;
    }

    public int getGaransiHari() {
        return garansiHari;
    }

    public void setGaransiHari(int garansiHari) {
        this.garansiHari = garansiHari;
    }

    @Override
    public String getId() {
        return idLayanan;
    }

    @Override
    public void setId(String id) {
        this.idLayanan = id;
    }

    @Override
    public String toString() {
        return idLayanan + " - " + namaLayanan;
    }
}
