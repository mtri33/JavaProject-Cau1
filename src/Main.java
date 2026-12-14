import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    private static class Task {
        final int id;
        final String title;
        volatile boolean done;

        Task(int id, String title, boolean done) {
            this.id = id;
            this.title = title;
            this.done = done;
        }

        String toJson() {
            return "{\"id\":" + id
                    + ",\"title\":\"" + escapeJson(title) + "\""
                    + ",\"done\":" + done + "}";
        }
    }

    private static final AtomicInteger NEXT_ID = new AtomicInteger(1);
    private static final List<Task> TASKS = new CopyOnWriteArrayList<>();

    static {
        TASKS.add(new Task(NEXT_ID.getAndIncrement(), "Tạo project Java Web", true));
        TASKS.add(new Task(NEXT_ID.getAndIncrement(), "Cấu hình GitHub Actions CI/CD", false));
        TASKS.add(new Task(NEXT_ID.getAndIncrement(), "Deploy tự động lên Hosting", false));
    }

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);

        server.createContext("/", exchange -> handleStatic(exchange, "web/index.html", "text/html; charset=UTF-8", "/"));
        server.createContext("/style.css", exchange -> handleStatic(exchange, "web/style.css", "text/css; charset=UTF-8", "/style.css"));
        server.createContext("/health", Main::handleHealth);
        server.createContext("/api/tasks", Main::handleTasks);
        server.createContext("/api/tasks/toggle", Main::handleToggleTask);
        server.createContext("/api/tasks/delete", Main::handleDeleteTask);

        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();
        System.out.println("Java Web Server running at http://localhost:" + port);
    }

    private static void handleStatic(HttpExchange exchange, String filePath, String contentType, String exactPath) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
            return;
        }
        String reqPath = exchange.getRequestURI().getPath();
        if (!exactPath.equals(reqPath)) {
            sendText(exchange, 404, "text/plain; charset=UTF-8", "404 Not Found");
            return;
        }
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            sendText(exchange, 404, "text/plain; charset=UTF-8", "File not found: " + filePath);
            return;
        }
        byte[] bytes = Files.readAllBytes(path);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static void handleHealth(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
            return;
        }
        sendJson(exchange, 200, "{\"status\":\"ok\"}");
    }

    private static void handleTasks(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        if ("GET".equalsIgnoreCase(method)) {
            sendJson(exchange, 200, tasksToJson());
            return;
        }
        if ("POST".equalsIgnoreCase(method)) {
            String body = readBody(exchange);
            String title = extractParam(body, "title");
            if (title == null || title.trim().isEmpty()) {
                sendJson(exchange, 400, "{\"error\":\"Title is required\"}");
                return;
            }
            Task created = new Task(NEXT_ID.getAndIncrement(), title.trim(), false);
            TASKS.add(created);
            sendJson(exchange, 201, created.toJson());
            return;
        }
        sendJson(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
    }

    private static void handleToggleTask(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
            return;
        }
        Integer id = parseId(readBody(exchange));
        if (id == null) {
            sendJson(exchange, 400, "{\"error\":\"Invalid id\"}");
            return;
        }
        for (Task task : TASKS) {
            if (task.id == id) {
                task.done = !task.done;
                sendJson(exchange, 200, task.toJson());
                return;
            }
        }
        sendJson(exchange, 404, "{\"error\":\"Task not found\"}");
    }

    private static void handleDeleteTask(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
            return;
        }
        Integer id = parseId(readBody(exchange));
        if (id == null) {
            sendJson(exchange, 400, "{\"error\":\"Invalid id\"}");
            return;
        }
        boolean removed = TASKS.removeIf(t -> t.id == id);
        if (!removed) {
            sendJson(exchange, 404, "{\"error\":\"Task not found\"}");
            return;
        }
        sendJson(exchange, 200, "{\"deleted\":true,\"id\":" + id + "}");
    }

    private static String tasksToJson() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < TASKS.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(TASKS.get(i).toJson());
        }
        sb.append(']');
        return sb.toString();
    }

    private static String readBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            byte[] data = is.readAllBytes();
            return new String(data, StandardCharsets.UTF_8);
        }
    }

    private static String extractParam(String formBody, String key) {
        if (formBody == null || formBody.isEmpty()) return null;
        for (String pair : formBody.split("&")) {
            int idx = pair.indexOf('=');
            if (idx > 0) {
                String k = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
                if (key.equals(k)) {
                    return URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
                }
            }
        }
        return null;
    }

    private static Integer parseId(String body) {
        String raw = extractParam(body, "id");
        if (raw == null) return null;
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        sendText(exchange, status, "application/json; charset=UTF-8", json);
    }

    private static void sendText(HttpExchange exchange, int status, String contentType, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder(s.length() + 16);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '\\': sb.append("\\\\"); break;
                case '"': sb.append("\\\""); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }
}
