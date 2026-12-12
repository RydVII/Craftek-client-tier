package model;

/** ENUM metode pada tabel pembayaran / penjualan. Label sama persis dengan nilai ENUM di database. */
public enum MetodeBayar {

    TUNAI("Tunai"),
    TRANSFER("Transfer"),
    QRIS("QRIS");

    private final String label;

    MetodeBayar(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** @return konstanta dari label database, atau null jika tidak dikenal. */
    public static MetodeBayar fromLabel(String label) {
        for (MetodeBayar v : values()) {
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
