package model;

import java.time.LocalDate;

/** Entity untuk tabel servis (Model pada pola MVC). */
public class Servis implements Identifiable {

    private String idServis;
    private String idPerangkat;
    private String idTeknisi;
    private LocalDate tanggalMasuk;
    private LocalDate tanggalSelesai;
    private String keluhan;
    private StatusServis status;

    public Servis() {
    }

    public Servis(String idServis, String idPerangkat, String idTeknisi, LocalDate tanggalMasuk, LocalDate tanggalSelesai, String keluhan, StatusServis status) {
        this.idServis = idServis;
        this.idPerangkat = idPerangkat;
        this.idTeknisi = idTeknisi;
        this.tanggalMasuk = tanggalMasuk;
        this.tanggalSelesai = tanggalSelesai;
        this.keluhan = keluhan;
        this.status = status;
    }

    public String getIdServis() {
        return idServis;
    }

    public void setIdServis(String idServis) {
        this.idServis = idServis;
    }

    public String getIdPerangkat() {
        return idPerangkat;
    }

    public void setIdPerangkat(String idPerangkat) {
        this.idPerangkat = idPerangkat;
    }

    public String getIdTeknisi() {
        return idTeknisi;
    }

    public void setIdTeknisi(String idTeknisi) {
        this.idTeknisi = idTeknisi;
    }

    public LocalDate getTanggalMasuk() {
        return tanggalMasuk;
    }

    public void setTanggalMasuk(LocalDate tanggalMasuk) {
        this.tanggalMasuk = tanggalMasuk;
    }

    public LocalDate getTanggalSelesai() {
        return tanggalSelesai;
    }

    public void setTanggalSelesai(LocalDate tanggalSelesai) {
        this.tanggalSelesai = tanggalSelesai;
    }

    public String getKeluhan() {
        return keluhan;
    }

    public void setKeluhan(String keluhan) {
        this.keluhan = keluhan;
    }

    public StatusServis getStatus() {
        return status;
    }

    public void setStatus(StatusServis status) {
        this.status = status;
    }

    @Override
    public String getId() {
        return idServis;
    }

    @Override
    public void setId(String id) {
        this.idServis = id;
    }

    @Override
    public String toString() {
        return idServis;
    }
}
