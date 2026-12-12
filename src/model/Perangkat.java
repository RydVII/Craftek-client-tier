package model;

/** Entity untuk tabel perangkat (Model pada pola MVC). */
public class Perangkat implements Identifiable {

    private String idPerangkat;
    private String idPelanggan;
    private String merk;
    private String tipe;
    private String serialNumber;
    private Integer tahun;

    public Perangkat() {
    }

    public Perangkat(String idPerangkat, String idPelanggan, String merk, String tipe, String serialNumber, Integer tahun) {
        this.idPerangkat = idPerangkat;
        this.idPelanggan = idPelanggan;
        this.merk = merk;
        this.tipe = tipe;
        this.serialNumber = serialNumber;
        this.tahun = tahun;
    }

    public String getIdPerangkat() {
        return idPerangkat;
    }

    public void setIdPerangkat(String idPerangkat) {
        this.idPerangkat = idPerangkat;
    }

    public String getIdPelanggan() {
        return idPelanggan;
    }

    public void setIdPelanggan(String idPelanggan) {
        this.idPelanggan = idPelanggan;
    }

    public String getMerk() {
        return merk;
    }

    public void setMerk(String merk) {
        this.merk = merk;
    }

    public String getTipe() {
        return tipe;
    }

    public void setTipe(String tipe) {
        this.tipe = tipe;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public Integer getTahun() {
        return tahun;
    }

    public void setTahun(Integer tahun) {
        this.tahun = tahun;
    }

    @Override
    public String getId() {
        return idPerangkat;
    }

    @Override
    public void setId(String id) {
        this.idPerangkat = id;
    }

    @Override
    public String toString() {
        return idPerangkat + " - " + merk + " " + tipe;
    }
}
