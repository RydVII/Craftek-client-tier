package model;

public class Pembayaran {
    private String idPembayaran;
    private String idServis;
    private String tanggalBayar;
    private int total;
    private String metode; // TUNAI, TRANSFER, QRIS

    public Pembayaran() {}

    public String getIdPembayaran() { return idPembayaran; }
    public void setIdPembayaran(String idPembayaran) { this.idPembayaran = idPembayaran; }

    public String getIdServis() { return idServis; }
    public void setIdServis(String idServis) { this.idServis = idServis; }

    public String getTanggalBayar() { return tanggalBayar; }
    public void setTanggalBayar(String tanggalBayar) { this.tanggalBayar = tanggalBayar; }

    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }

    public String getMetode() { return metode; }
    public void setMetode(String metode) { this.metode = metode; }
}
