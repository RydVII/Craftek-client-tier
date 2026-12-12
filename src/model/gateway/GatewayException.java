package model.gateway;

/** Kegagalan saat client berkomunikasi dengan application-tier (atau aturan bisnis ditolak server). */
public class GatewayException extends Exception {
    public GatewayException(String message) {
        super(message);
    }

    public GatewayException(String message, Throwable cause) {
        super(message, cause);
    }
}
