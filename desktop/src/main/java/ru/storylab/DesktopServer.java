package ru.storylab;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public final class DesktopServer {
    private static final int MAX_FORM_BYTES = 4096;
    private final StoryGenerator generator = new StoryGenerator();

    public static void main(String[] args) throws IOException {
        int port = args.length == 0 ? 8080 : Integer.parseInt(args[0]);
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/", new DesktopServer()::handle);
        server.start();
        System.out.println("Storylab: http://127.0.0.1:" + server.getAddress().getPort());
    }

    private void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            switch (exchange.getRequestURI().getPath()) {
                case "/", "/index.html" -> serveAsset(exchange, "index.html", "text/html");
                case "/style.css" -> serveAsset(exchange, "style.css", "text/css");
                case "/app.js" -> serveAsset(exchange, "app.js", "text/javascript");
                case "/generate" -> generate(exchange);
                default -> sendText(exchange, 404, "Страница не найдена.");
            }
        }
    }

    private void serveAsset(HttpExchange exchange, String name, String type) throws IOException {
        if (!allowMethod(exchange, "GET")) {
            return;
        }
        try (InputStream asset = DesktopServer.class.getResourceAsStream("/" + name)) {
            if (asset == null) {
                sendText(exchange, 500, "В сборке отсутствует файл " + name + ".");
                return;
            }
            send(exchange, 200, type, asset.readAllBytes());
        }
    }

    private void generate(HttpExchange exchange) throws IOException {
        if (!allowMethod(exchange, "POST")) {
            return;
        }
        byte[] body = exchange.getRequestBody().readNBytes(MAX_FORM_BYTES + 1);
        if (body.length > MAX_FORM_BYTES) {
            sendText(exchange, 413, "Слишком длинные вводные.");
            return;
        }
        Map<String, String> params;
        StoryGenerator.Genre genre;
        StoryGenerator.Length length;
        try {
            params = parseForm(new String(body, StandardCharsets.UTF_8));
            genre = StoryGenerator.Genre.valueOf(params.getOrDefault("genre", ""));
            length = StoryGenerator.Length.valueOf(params.getOrDefault("length", ""));
        } catch (IllegalArgumentException exception) {
            sendText(exchange, 400, "Проверьте параметры истории.");
            return;
        }

        String story;
        try {
            story = generator.generate(params.get("name"), params.get("traits"), params.get("place"), genre, length);
        } catch (IllegalArgumentException exception) {
            sendText(exchange, 400, exception.getMessage());
            return;
        }
        sendText(exchange, 200, story);
    }

    private static Map<String, String> parseForm(String body) {
        Map<String, String> fields = new HashMap<>();
        for (String pair : body.split("&")) {
            int separator = pair.indexOf('=');
            if (separator >= 0) {
                fields.put(URLDecoder.decode(pair.substring(0, separator), StandardCharsets.UTF_8),
                        URLDecoder.decode(pair.substring(separator + 1), StandardCharsets.UTF_8));
            }
        }
        return fields;
    }

    private static boolean allowMethod(HttpExchange exchange, String method) throws IOException {
        if (method.equals(exchange.getRequestMethod())) {
            return true;
        }
        exchange.getResponseHeaders().set("Allow", method);
        sendText(exchange, 405, "Этот метод запроса не поддерживается.");
        return false;
    }

    private static void sendText(HttpExchange exchange, int status, String text) throws IOException {
        send(exchange, status, "text/plain", text.getBytes(StandardCharsets.UTF_8));
    }

    private static void send(HttpExchange exchange, int status, String type, byte[] body) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", type + "; charset=UTF-8");
        exchange.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        exchange.sendResponseHeaders(status, body.length);
        exchange.getResponseBody().write(body);
    }
}
