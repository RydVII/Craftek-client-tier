package api;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.List;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public class RealtimeClient {
    public static final String WS_URL = System.getenv("CRAFTEK_WS_URL") != null
            ? System.getenv("CRAFTEK_WS_URL")
            : "ws://localhost:3000";

    private final List<Consumer<String>> listeners = new CopyOnWriteArrayList<>();
    private final StringBuilder buffer = new StringBuilder();
    private WebSocket webSocket;

    public void addListener(Consumer<String> listener) {
        listeners.add(listener);
    }

    public void connect(Consumer<Boolean> onStatusChanged) {
        HttpClient.newHttpClient()
                .newWebSocketBuilder()
                .buildAsync(URI.create(WS_URL), new WebSocket.Listener() {
                    @Override
                    public void onOpen(WebSocket ws) {
                        webSocket = ws;
                        if (onStatusChanged != null) onStatusChanged.accept(true);
                        ws.request(1);
                    }

                    @Override
                    public CompletionStage<?> onText(WebSocket ws, CharSequence data, boolean last) {
                        buffer.append(data);
                        if (last) {
                            String msg = buffer.toString();
                            buffer.setLength(0);
                            for (Consumer<String> l : listeners) {
                                l.accept(msg);
                            }
                        }
                        ws.request(1);
                        return null;
                    }

                    @Override
                    public CompletionStage<?> onClose(WebSocket ws, int statusCode, String reason) {
                        if (onStatusChanged != null) onStatusChanged.accept(false);
                        return null;
                    }

                    @Override
                    public void onError(WebSocket ws, Throwable error) {
                        if (onStatusChanged != null) onStatusChanged.accept(false);
                    }
                })
                .exceptionally(ex -> {
                    if (onStatusChanged != null) onStatusChanged.accept(false);
                    return null;
                });
    }

    public void disconnect() {
        if (webSocket != null) {
            webSocket.sendClose(WebSocket.NORMAL_CLOSURE, "closing");
        }
    }
}
