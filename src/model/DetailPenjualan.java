package model;

public class DetailPenjualan {
    private String idDetailPenjualan;
    private String idPenjualan;
    private String idBarang;
    private String namaBarang; // bantu tampilan di tabel keranjang
    private int jumlah;
    private int hargaSatuan;
    private int subtotal;

    public DetailPenjualan() {}

    public DetailPenjualan(String idBarang, String namaBarang, int jumlah, int hargaSatuan) {
        this.idBarang = idBarang;
        this.namaBarang = namaBarang;
        this.jumlah = jumlah;
        this.hargaSatuan = hargaSatuan;
        this.subtotal = jumlah * hargaSatuan;
    }

    public String getIdDetailPenjualan() { return idDetailPenjualan; }
    public String getIdPenjualan() { return idPenjualan; }
    public String getIdBarang() { return idBarang; }
    public String getNamaBarang() { return namaBarang; }
    public int getJumlah() { return jumlah; }
    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
        this.subtotal = this.jumlah * this.hargaSatuan;
    }
    public int getHargaSatuan() { return hargaSatuan; }
    public int getSubtotal() { return subtotal; }
}
