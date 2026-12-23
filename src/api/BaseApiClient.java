package api;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public abstract class BaseApiClient {
    public static final String BASE_URL = System.getenv("CRAFTEK_API_URL") != null
            ? System.getenv("CRAFTEK_API_URL")
            : "http://localhost/Craftek-application-tier/public/api";

    protected final HttpClient client;
    protected final Gson gson;

    protected BaseApiClient() {
        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.gson = new Gson();
    }

    protected String sendGet(String path) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .timeout(Duration.ofSeconds(30))
                .GET()
                .build();
        return execute(req);
    }

    protected String sendPost(String path, Object body) throws Exception {
        String json = gson.toJson(body);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        return execute(req);
    }

    protected void sendDelete(String path) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .timeout(Duration.ofSeconds(30))
                .DELETE()
                .build();
        execute(req);
    }

    private String execute(HttpRequest req) throws Exception {
        HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() >= 200 && res.statusCode() < 300) {
            return res.body();
        }
        String msg = "HTTP " + res.statusCode();
        try {
            JsonObject obj = JsonParser.parseString(res.body()).getAsJsonObject();
            if (obj.has("message")) {
                msg = obj.get("message").getAsString();
            }
        } catch (Exception ignored) {}
        throw new Exception(msg);
    }
}
