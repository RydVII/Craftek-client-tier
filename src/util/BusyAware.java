package util;

/** Komponen view yang dapat menampilkan status "sedang memproses" (loading). */
public interface BusyAware {
    void setBusy(boolean busy);
}
