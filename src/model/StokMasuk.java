package model;

import java.time.LocalDate;

/** Entity untuk tabel stok_masuk (Model pada pola MVC). */
public class StokMasuk implements Identifiable {

    private String idStokMasuk;
    private String idSupplier;
    private String idBarang;
    private LocalDate tanggal;
    private int jumlah;
    private int hargaBeli;

    public StokMasuk() {
    }

    public StokMasuk(String idStokMasuk, String idSupplier, String idBarang, LocalDate tanggal, int jumlah, int hargaBeli) {
        this.idStokMasuk = idStokMasuk;
        this.idSupplier = idSupplier;
        this.idBarang = idBarang;
        this.tanggal = tanggal;
        this.jumlah = jumlah;
        this.hargaBeli = hargaBeli;
    }

    public String getIdStokMasuk() {
        return idStokMasuk;
    }

    public void setIdStokMasuk(String idStokMasuk) {
        this.idStokMasuk = idStokMasuk;
    }

    public String getIdSupplier() {
        return idSupplier;
    }

    public void setIdSupplier(String idSupplier) {
        this.idSupplier = idSupplier;
    }

    public String getIdBarang() {
        return idBarang;
    }

    public void setIdBarang(String idBarang) {
        this.idBarang = idBarang;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }

    public int getHargaBeli() {
        return hargaBeli;
    }

    public void setHargaBeli(int hargaBeli) {
        this.hargaBeli = hargaBeli;
    }

    @Override
    public String getId() {
        return idStokMasuk;
    }

    @Override
    public void setId(String id) {
        this.idStokMasuk = id;
    }

    @Override
    public String toString() {
        return idStokMasuk;
    }
}
