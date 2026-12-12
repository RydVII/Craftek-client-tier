package model;

/** Entity untuk tabel supplier (Model pada pola MVC). */
public class Supplier implements Identifiable {

    private String idSupplier;
    private String namaSupplier;
    private String noHp;
    private String alamat;

    public Supplier() {
    }

    public Supplier(String idSupplier, String namaSupplier, String noHp, String alamat) {
        this.idSupplier = idSupplier;
        this.namaSupplier = namaSupplier;
        this.noHp = noHp;
        this.alamat = alamat;
    }

    public String getIdSupplier() {
        return idSupplier;
    }

    public void setIdSupplier(String idSupplier) {
        this.idSupplier = idSupplier;
    }

    public String getNamaSupplier() {
        return namaSupplier;
    }

    public void setNamaSupplier(String namaSupplier) {
        this.namaSupplier = namaSupplier;
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    @Override
    public String getId() {
        return idSupplier;
    }

    @Override
    public void setId(String id) {
        this.idSupplier = id;
    }

    @Override
    public String toString() {
        return idSupplier + " - " + namaSupplier;
    }
}
