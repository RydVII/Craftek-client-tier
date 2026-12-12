package util;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/** Format tampilan angka dan tanggal (lokal Indonesia). */
public final class Format {

    public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final Locale ID = Locale.forLanguageTag("id-ID");

    private Format() {
    }

    public static String rupiah(long amount) {
        return "Rp " + NumberFormat.getInstance(ID).format(amount);
    }

    public static String number(long value) {
        return NumberFormat.getInstance(ID).format(value);
    }

    public static String date(LocalDate date) {
        return date == null ? "-" : DATE.format(date);
    }

    /** @return tanggal hasil parse, atau {@code null} jika teks tidak sesuai format dd-MM-yyyy. */
    public static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text.trim(), DATE);
        } catch (DateTimeParseException | NullPointerException e) {
            return null;
        }
    }
}
