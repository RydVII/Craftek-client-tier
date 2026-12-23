package model;

public class Penjualan {
    private String idPenjualan;
    private String idPelanggan; // boleh null (pembeli umum)
    private String tanggal;
    private int total;
    private String metode; // TUNAI, TRANSFER, QRIS

    public Penjualan() {}

    public String getIdPenjualan() { return idPenjualan; }
    public void setIdPenjualan(String idPenjualan) { this.idPenjualan = idPenjualan; }

    public String getIdPelanggan() { return idPelanggan; }
    public void setIdPelanggan(String idPelanggan) { this.idPelanggan = idPelanggan; }

    public String getTanggal() { return tanggal; }
    public void setTanggal(String tanggal) { this.tanggal = tanggal; }

    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }

    public String getMetode() { return metode; }
    public void setMetode(String metode) { this.metode = metode; }
}
