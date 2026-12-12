package util;

import java.time.LocalDate;

/** Validasi input form. Setiap pelanggaran dilempar sebagai {@link ValidationException}. */
public final class Validator {

    private Validator() {
    }

    /** @return teks yang sudah di-trim, atau {@code null} bila kosong dan tidak wajib. */
    public static String text(String label, String value, int max, boolean required) throws ValidationException {
        String v = value == null ? "" : value.trim();
        if (v.isEmpty()) {
            if (required) {
                throw new ValidationException(label + " wajib diisi.");
            }
            return null;
        }
        if (v.length() > max) {
            throw new ValidationException(label + " maksimal " + max + " karakter.");
        }
        return v;
    }

    /** Nomor HP: angka, boleh diawali + dan mengandung spasi/strip, 8-20 karakter. */
    public static String phone(String label, String value, boolean required) throws ValidationException {
        String v = text(label, value, 20, required);
        if (v != null && !v.matches("\\+?[0-9][0-9\\- ]{6,18}[0-9]")) {
            throw new ValidationException(label + " tidak valid (gunakan angka, contoh 081234567890).");
        }
        return v;
    }

    public static int integer(String label, String value, int min) throws ValidationException {
        String v = value == null ? "" : value.trim().replace(".", "");
        if (v.isEmpty()) {
            throw new ValidationException(label + " wajib diisi.");
        }
        try {
            int n = Integer.parseInt(v);
            if (n < min) {
                throw new ValidationException(label + " minimal " + min + ".");
            }
            return n;
        } catch (NumberFormatException e) {
            throw new ValidationException(label + " harus berupa angka bulat.");
        }
    }

    /** @return angka, atau {@code null} bila kosong. */
    public static Integer optionalInteger(String label, String value, int min, int max) throws ValidationException {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        int n = integer(label, value, min);
        if (n > max) {
            throw new ValidationException(label + " maksimal " + max + ".");
        }
        return n;
    }

    public static <T> T selected(String label, T value) throws ValidationException {
        if (value == null) {
            throw new ValidationException(label + " harus dipilih.");
        }
        return value;
    }

    public static LocalDate date(String label, String value, boolean required) throws ValidationException {
        if (value == null || value.trim().isEmpty()) {
            if (required) {
                throw new ValidationException(label + " wajib diisi.");
            }
            return null;
        }
        LocalDate d = Format.parseDate(value);
        if (d == null) {
            throw new ValidationException(label + " tidak valid (format dd-MM-yyyy, contoh 25-12-2026).");
        }
        return d;
    }
}
