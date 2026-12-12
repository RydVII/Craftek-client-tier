package model;

/** Entity untuk tabel teknisi (Model pada pola MVC). */
public class Teknisi implements Identifiable {

    private String idTeknisi;
    private String nama;
    private String noHp;
    private String spesialisasi;

    public Teknisi() {
    }

    public Teknisi(String idTeknisi, String nama, String noHp, String spesialisasi) {
        this.idTeknisi = idTeknisi;
        this.nama = nama;
        this.noHp = noHp;
        this.spesialisasi = spesialisasi;
    }

    public String getIdTeknisi() {
        return idTeknisi;
    }

    public void setIdTeknisi(String idTeknisi) {
        this.idTeknisi = idTeknisi;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    public String getSpesialisasi() {
        return spesialisasi;
    }

    public void setSpesialisasi(String spesialisasi) {
        this.spesialisasi = spesialisasi;
    }

    @Override
    public String getId() {
        return idTeknisi;
    }

    @Override
    public void setId(String id) {
        this.idTeknisi = id;
    }

    @Override
    public String toString() {
        return idTeknisi + " - " + nama;
    }
}
