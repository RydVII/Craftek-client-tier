package model;

/** ENUM kategori pada tabel barang. Label sama persis dengan nilai ENUM di database. */
public enum KategoriBarang {

    LAPTOP("Laptop"),
    SPAREPART("Sparepart"),
    AKSESORIS("Aksesoris");

    private final String label;

    KategoriBarang(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** @return konstanta dari label database, atau null jika tidak dikenal. */
    public static KategoriBarang fromLabel(String label) {
        for (KategoriBarang v : values()) {
            if (v.label.equalsIgnoreCase(label)) {
                return v;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return label;
    }
}
