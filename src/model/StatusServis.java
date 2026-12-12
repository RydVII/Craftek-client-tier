package model;

/** ENUM status pada tabel servis (urutan = alur pengerjaan). Label sama persis dengan nilai ENUM di database. */
public enum StatusServis {

    MENUNGGU("Menunggu"),
    DIKERJAKAN("Dikerjakan"),
    SELESAI("Selesai"),
    DIAMBIL("Diambil");

    private final String label;

    StatusServis(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** @return konstanta dari label database, atau null jika tidak dikenal. */
    public static StatusServis fromLabel(String label) {
        for (StatusServis v : values()) {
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
