package util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import com.google.gson.reflect.TypeToken;
import java.time.LocalDate;
import java.util.List;

/**
 * Konversi entity <-> JSON memakai Gson (lib/gson-*.jar).
 * Dipakai oleh implementasi gateway "remote" saat berkomunikasi dengan application-tier.
 * Tanggal ditulis format ISO (yyyy-MM-dd); enum ditulis sebagai nama konstanta.
 */
public final class Json {

    private static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(LocalDate.class,
                    (JsonSerializer<LocalDate>) (src, type, ctx) -> new JsonPrimitive(src.toString()))
            .registerTypeAdapter(LocalDate.class,
                    (JsonDeserializer<LocalDate>) (json, type, ctx) -> LocalDate.parse(json.getAsString()))
            .create();

    private Json() {
    }

    public static String toJson(Object value) {
        return GSON.toJson(value);
    }

    public static <T> T fromJson(String json, Class<T> type) {
        return GSON.fromJson(json, type);
    }

    public static <T> List<T> fromJsonList(String json, Class<T> elementType) {
        return GSON.fromJson(json, TypeToken.getParameterized(List.class, elementType).getType());
    }
}
