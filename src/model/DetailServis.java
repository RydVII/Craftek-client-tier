package model;

/** Entity untuk tabel detail_servis (Model pada pola MVC). */
public class DetailServis implements Identifiable {

    private String idDetail;
    private String idServis;
    private String idLayanan;
    private String idBarang;
    private int jumlah;
    private int subtotal;

    public DetailServis() {
    }

    public DetailServis(String idDetail, String idServis, String idLayanan, String idBarang, int jumlah, int subtotal) {
        this.idDetail = idDetail;
        this.idServis = idServis;
        this.idLayanan = idLayanan;
        this.idBarang = idBarang;
        this.jumlah = jumlah;
        this.subtotal = subtotal;
    }

    public String getIdDetail() {
        return idDetail;
    }

    public void setIdDetail(String idDetail) {
        this.idDetail = idDetail;
    }

    public String getIdServis() {
        return idServis;
    }

    public void setIdServis(String idServis) {
        this.idServis = idServis;
    }

    public String getIdLayanan() {
        return idLayanan;
    }

    public void setIdLayanan(String idLayanan) {
        this.idLayanan = idLayanan;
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

    public int getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(int subtotal) {
        this.subtotal = subtotal;
    }

    @Override
    public String getId() {
        return idDetail;
    }

    @Override
    public void setId(String id) {
        this.idDetail = id;
    }

    @Override
    public String toString() {
        return idDetail;
    }
}
