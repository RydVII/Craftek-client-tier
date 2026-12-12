package model;

import java.time.LocalDate;

/** Entity untuk tabel pembayaran (Model pada pola MVC). */
public class Pembayaran implements Identifiable {

    private String idPembayaran;
    private String idServis;
    private LocalDate tanggalBayar;
    private int total;
    private MetodeBayar metode;

    public Pembayaran() {
    }

    public Pembayaran(String idPembayaran, String idServis, LocalDate tanggalBayar, int total, MetodeBayar metode) {
        this.idPembayaran = idPembayaran;
        this.idServis = idServis;
        this.tanggalBayar = tanggalBayar;
        this.total = total;
        this.metode = metode;
    }

    public String getIdPembayaran() {
        return idPembayaran;
    }

    public void setIdPembayaran(String idPembayaran) {
        this.idPembayaran = idPembayaran;
    }

    public String getIdServis() {
        return idServis;
    }

    public void setIdServis(String idServis) {
        this.idServis = idServis;
    }

    public LocalDate getTanggalBayar() {
        return tanggalBayar;
    }

    public void setTanggalBayar(LocalDate tanggalBayar) {
        this.tanggalBayar = tanggalBayar;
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
        return idPembayaran;
    }

    @Override
    public void setId(String id) {
        this.idPembayaran = id;
    }

    @Override
    public String toString() {
        return idPembayaran;
    }
}
