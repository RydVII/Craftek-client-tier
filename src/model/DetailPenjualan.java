package model;

/** Entity untuk tabel detail_penjualan (Model pada pola MVC). */
public class DetailPenjualan implements Identifiable {

    private String idDetailPenjualan;
    private String idPenjualan;
    private String idBarang;
    private int jumlah;
    private int hargaSatuan;
    private int subtotal;

    public DetailPenjualan() {
    }

    public DetailPenjualan(String idDetailPenjualan, String idPenjualan, String idBarang, int jumlah, int hargaSatuan, int subtotal) {
        this.idDetailPenjualan = idDetailPenjualan;
        this.idPenjualan = idPenjualan;
        this.idBarang = idBarang;
        this.jumlah = jumlah;
        this.hargaSatuan = hargaSatuan;
        this.subtotal = subtotal;
    }

    public String getIdDetailPenjualan() {
        return idDetailPenjualan;
    }

    public void setIdDetailPenjualan(String idDetailPenjualan) {
        this.idDetailPenjualan = idDetailPenjualan;
    }

    public String getIdPenjualan() {
        return idPenjualan;
    }

    public void setIdPenjualan(String idPenjualan) {
        this.idPenjualan = idPenjualan;
    }

    public String getIdBarang() {
        return idBarang;
    }

    public void setIdBarang(String idBarang) {
        this.idBarang = idBarang;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }

    public int getHargaSatuan() {
        return hargaSatuan;
    }

    public void setHargaSatuan(int hargaSatuan) {
        this.hargaSatuan = hargaSatuan;
    }

    public int getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(int subtotal) {
        this.subtotal = subtotal;
    }

    @Override
    public String getId() {
        return idDetailPenjualan;
    }

    @Override
    public void setId(String id) {
        this.idDetailPenjualan = id;
    }

    @Override
    public String toString() {
        return idDetailPenjualan;
    }
}
