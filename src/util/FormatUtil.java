package util;

import java.text.NumberFormat;
import java.util.Locale;

public final class FormatUtil {
    private static final NumberFormat ID_FORMAT =
            NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID"));

    private FormatUtil() {}

    public static String rupiah(long amount) {
        return "Rp " + ID_FORMAT.format(amount);
    }

    public static String rupiah(Object value) {
        if (value == null) return "Rp 0";
        if (value instanceof Number n) {
            return rupiah(n.longValue());
        }
        try {
            return rupiah((long) Double.parseDouble(value.toString()));
        } catch (NumberFormatException e) {
            return value.toString();
        }
    }
}
