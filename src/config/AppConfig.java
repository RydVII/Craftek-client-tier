package config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Membaca konfigurasi aplikasi dari berkas {@code app.properties}.
 * Urutan pencarian: folder kerja (root proyek) -> classpath. Nilai juga bisa
 * ditimpa lewat opsi JVM, mis. {@code -Dcraftek.mode=memory}.
 */
public final class AppConfig {

    public static final String APP_TITLE = "Craftek Computer - Sistem Manajemen Servis Laptop / Counter";

    private static final Properties PROPS = new Properties();

    static {
        Path file = Paths.get("app.properties");
        try {
            if (Files.exists(file)) {
                try (InputStream in = Files.newInputStream(file)) {
                    PROPS.load(in);
                }
            } else {
                try (InputStream in = AppConfig.class.getResourceAsStream("/app.properties")) {
                    if (in != null) {
                        PROPS.load(in);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Gagal membaca app.properties: " + e.getMessage());
        }
    }

    private AppConfig() {
    }

    private static String get(String key, String sysProp, String def) {
        return System.getProperty(sysProp, PROPS.getProperty(key, def)).trim();
    }

    public static String gatewayMode() {
        return get("gateway.mode", "craftek.mode", "memory").toLowerCase();
    }

    public static int latencyMs() {
        try {
            return Integer.parseInt(get("gateway.latency.ms", "craftek.latency", "0"));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public static String appTierUrl() {
        return get("app-tier.url", "craftek.apptier", "http://localhost:8080");
    }

    public static String realtimeUrl() {
        return get("realtime.url", "craftek.realtime", "ws://localhost:8081/ws");
    }
}
