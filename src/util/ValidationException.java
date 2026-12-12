package util;

/** Dilempar controller saat input pada form tidak valid. */
public class ValidationException extends Exception {
    public ValidationException(String message) {
        super(message);
    }
}
