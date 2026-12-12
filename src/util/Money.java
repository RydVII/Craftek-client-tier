package util;

/**
 * Nilai rupiah. Dipakai pada kolom tabel agar tampil "Rp 1.500.000",
 * rata kanan, dan tetap bisa diurutkan secara numerik.
 */
public final class Money implements Comparable<Money> {

    private final long amount;

    private Money(long amount) {
        this.amount = amount;
    }

    public static Money of(long amount) {
        return new Money(amount);
    }

    public long getAmount() {
        return amount;
    }

    @Override
    public int compareTo(Money other) {
        return Long.compare(amount, other.amount);
    }

    @Override
    public String toString() {
        return Format.rupiah(amount);
    }
}
