package model;

public class PelangganOption {
    private String idPelanggan;
    private String nama;

    public PelangganOption() {}

    public PelangganOption(String idPelanggan, String nama) {
        this.idPelanggan = idPelanggan;
        this.nama = nama;
    }

    public String getIdPelanggan() { return idPelanggan; }
    public String getNama() { return nama; }

    @Override
    public String toString() {
        return idPelanggan == null ? "- Pembeli Umum -" : idPelanggan + " - " + nama;
    }
}
