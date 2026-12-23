package model;

public class BarangOption {
    private String idBarang;
    private String namaBarang;
    private int harga;
    private int stok;

    public BarangOption() {}

    public String getIdBarang() { return idBarang; }
    public String getNamaBarang() { return namaBarang; }
    public int getHarga() { return harga; }
    public int getStok() { return stok; }

    @Override
    public String toString() {
        return idBarang + " - " + namaBarang + " (Stok: " + stok + ")";
    }
}
