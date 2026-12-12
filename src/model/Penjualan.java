package model;

import java.time.LocalDate;

/** Entity untuk tabel penjualan (Model pada pola MVC). */
public class Penjualan implements Identifiable {

    private String idPenjualan;
    private String idPelanggan;
    private LocalDate tanggal;
    private int total;
    private MetodeBayar metode;

    public Penjualan() {
    }

    public Penjualan(String idPenjualan, String idPelanggan, LocalDate tanggal, int total, MetodeBayar metode) {
        this.idPenjualan = idPenjualan;
        this.idPelanggan = idPelanggan;
        this.tanggal = tanggal;
        this.total = total;
        this.metode = metode;
    }

    public String getIdPenjualan() {
        return idPenjualan;
    }

    public void setIdPenjualan(String idPenjualan) {
        this.idPenjualan = idPenjualan;
    }

    public String getIdPelanggan() {
        return idPelanggan;
    }

    public void setIdPelanggan(String idPelanggan) {
        this.idPelanggan = idPelanggan;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public MetodeBayar getMetode() {
        return metode;
    }

    public void setMetode(MetodeBayar metode) {
        this.metode = metode;
    }

    @Override
    public String getId() {
        return idPenjualan;
    }

    @Override
    public void setId(String id) {
        this.idPenjualan = id;
    }

    @Override
    public String toString() {
        return idPenjualan;
    }
}
