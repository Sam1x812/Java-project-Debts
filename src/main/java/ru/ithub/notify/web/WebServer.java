package ru.ithub.notify.web;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import ru.ithub.notify.mail.MailSender;
import ru.ithub.notify.model.DisciplineResult;
import ru.ithub.notify.model.Notification;
import ru.ithub.notify.parser.ExcelPaths;
import ru.ithub.notify.parser.PerformanceParser;
import ru.ithub.notify.service.AppLog;
import ru.ithub.notify.service.NotificationService;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Простой веб-сервер на JDK (без Spring).
 * Фронтенд лежит в resources/web/
 * API: /api/...
 *
 * Объяснение на защите:
 * браузер открывает HTML, JavaScript дергает наш API, Java читает Excel и делает PDF.
 */
public class WebServer {

    public static final int PORT = 8080;

    private final NotificationService service = new NotificationService();

    public void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        server.createContext("/", this::handleStatic);
        server.createContext("/api/status", ex -> {
            if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
                send(ex, 405, "{\"error\":\"method\"}");
                return;
            }
            sendJson(ex, JsonUtil.obj(service.status()));
        });
        server.createContext("/api/students", this::handleStudents);
        server.createContext("/api/reload", ex -> {
            if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
                send(ex, 405, "{\"error\":\"POST only\"}");
                return;
            }
            List<Notification> list = service.loadNotifications();
            sendJson(ex, "{\"ok\":true,\"count\":" + list.size() + "}");
        });
        server.createContext("/api/generate", this::handleGenerate);
        server.createContext("/api/send", this::handleSend);
        server.createContext("/api/pdfs", ex -> {
            sendJson(ex, JsonUtil.arr(service.listPdfFiles()));
        });
        server.createContext("/api/log", ex -> {
            sendJson(ex, JsonUtil.arr(AppLog.recent()));
        });
        server.createContext("/api/upload", this::handleUpload);
        server.createContext("/files/", this::handleFiles);

        server.setExecutor(null);
        server.start();

        AppLog.add("Веб-сервер запущен: http://localhost:" + PORT);
        System.out.println();
        System.out.println("========================================");
        System.out.println("  Открой в браузере:");
        System.out.println("  http://localhost:" + PORT);
        System.out.println("========================================");
        System.out.println();
    }

    private void handleStudents(HttpExchange ex) throws IOException {
        if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
            send(ex, 405, "{\"error\":\"GET only\"}");
            return;
        }

        String path = ex.getRequestURI().getPath(); // /api/students or /api/students/...
        String prefix = "/api/students/";
        if (path.equals("/api/students") || path.equals("/api/students/")) {
            List<Map<String, Object>> rows = new ArrayList<>();
            for (Notification n : service.getCachedOrLoad()) {
                rows.add(summary(n));
            }
            sendJson(ex, JsonUtil.arr(rows));
            return;
        }

        String keyEncoded = path.substring(prefix.length());
        String key = urlDecode(keyEncoded);
        Notification n = service.findByKey(key);
        if (n == null) {
            send(ex, 404, "{\"error\":\"not found\"}");
            return;
        }
        sendJson(ex, JsonUtil.obj(detail(n)));
    }

    private void handleGenerate(HttpExchange ex) throws IOException {
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            send(ex, 405, "{\"error\":\"POST only\"}");
            return;
        }
        String path = ex.getRequestURI().getPath();
        if (path.equals("/api/generate") || path.equals("/api/generate/")) {
            List<Path> paths = service.generateAllPdf();
            sendJson(ex, "{\"ok\":true,\"count\":" + paths.size() + "}");
            return;
        }
        String key = urlDecode(path.substring("/api/generate/".length()));
        Path pdf = service.generatePdf(key);
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("ok", true);
        resp.put("file", pdf.getFileName().toString());
        sendJson(ex, JsonUtil.obj(resp));
    }

    private void handleSend(HttpExchange ex) throws IOException {
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            send(ex, 405, "{\"error\":\"POST only\"}");
            return;
        }
        String path = ex.getRequestURI().getPath();
        if (!path.startsWith("/api/send/")) {
            send(ex, 400, "{\"error\":\"нужен ключ студента\"}");
            return;
        }
        String key = urlDecode(path.substring("/api/send/".length()));
        MailSender.SendResult result = service.sendOne(key);
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("ok", result.ok);
        resp.put("message", result.message);
        sendJson(ex, JsonUtil.obj(resp));
    }

    private void handleUpload(HttpExchange ex) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) {
            Headers h = ex.getResponseHeaders();
            h.set("Access-Control-Allow-Origin", "*");
            h.set("Access-Control-Allow-Methods", "POST, OPTIONS");
            h.set("Access-Control-Allow-Headers", "Content-Type, X-Filename");
            ex.sendResponseHeaders(204, -1);
            return;
        }
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            send(ex, 405, "{\"error\":\"POST only\"}");
            return;
        }

        String path = ex.getRequestURI().getPath(); // /api/upload/contacts
        String kind = path.substring("/api/upload".length());
        if (kind.startsWith("/")) {
            kind = kind.substring(1);
        }
        kind = kind.trim().toLowerCase();

        Path target;
        switch (kind) {
            case "performance" -> target = ExcelPaths.PERFORMANCE;
            case "debt" -> target = ExcelPaths.DEBT;
            case "contacts" -> target = ExcelPaths.CONTACTS;
            default -> {
                send(ex, 400, "{\"error\":\"kind: performance|debt|contacts\"}");
                return;
            }
        }

        Files.createDirectories(ExcelPaths.DATA_DIR);
        byte[] body = ex.getRequestBody().readAllBytes();
        if (body.length < 100) {
            send(ex, 400, "{\"error\":\"пустой файл\"}");
            return;
        }
        Files.write(target, body);

        AppLog.add("Загружен Excel (" + kind + "): " + target.getFileName());
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("ok", true);
        resp.put("file", target.getFileName().toString());
        sendJson(ex, JsonUtil.obj(resp));
    }

    private void handleFiles(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath(); // /files/xxx.pdf
        String name = path.substring("/files/".length());
        name = Path.of(name).getFileName().toString(); // защита от ../
        Path file = Path.of("out", name);
        if (!Files.exists(file)) {
            send(ex, 404, "not found");
            return;
        }
        byte[] bytes = Files.readAllBytes(file);
        Headers h = ex.getResponseHeaders();
        h.set("Content-Type", "application/pdf");
        h.set("Content-Disposition", "inline; filename=\"" + name + "\"");
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private void handleStatic(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        if (path.equals("/")) {
            path = "/index.html";
        }
        if (path.contains("..")) {
            send(ex, 400, "bad path");
            return;
        }

        String resource = "/web" + path;
        try (InputStream in = WebServer.class.getResourceAsStream(resource)) {
            if (in == null) {
                send(ex, 404, "Нет файла: " + path);
                return;
            }
            byte[] bytes = in.readAllBytes();
            Headers h = ex.getResponseHeaders();
            h.set("Content-Type", contentType(path));
            ex.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = ex.getResponseBody()) {
                os.write(bytes);
            }
        }
    }

    private Map<String, Object> summary(Notification n) {
        Map<String, Object> m = new LinkedHashMap<>();
        String key = PerformanceParser.key(n.getStudent());
        m.put("key", key);
        m.put("fullName", n.getStudent().getFullName());
        m.put("group", n.getStudent().getGroup());
        m.put("disciplines", n.getDisciplines().size());
        int debtSum = 0;
        for (DisciplineResult d : n.getDisciplines()) {
            debtSum += d.getDebtControlPoints();
        }
        m.put("debtSum", debtSum);
        boolean hasMail = n.getContact() != null
                && n.getContact().getParentEmail() != null
                && !n.getContact().getParentEmail().isBlank();
        m.put("hasRealEmail", hasMail);
        m.put("parentName", n.getContact() == null ? "" : n.getContact().getParentFullName());
        m.put("parentEmail", n.getContact() == null ? "" : n.getContact().getParentEmail());
        return m;
    }

    private Map<String, Object> detail(Notification n) {
        Map<String, Object> m = summary(n);
        List<Map<String, Object>> discs = new ArrayList<>();
        for (DisciplineResult d : n.getDisciplines()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("name", d.getDisciplineName());
            row.put("started", d.getStartedControlPoints());
            row.put("passed", d.getPassedControlPoints());
            row.put("waiting", d.getWaitingControlPoints());
            row.put("debt", d.getDebtControlPoints());
            row.put("available", d.getAvailablePoints());
            row.put("earned", d.getEarnedPoints());
            discs.add(row);
        }
        m.put("rows", discs);
        m.put("reportDate", n.getReportDate());
        return m;
    }

    private void sendJson(HttpExchange ex, String json) throws IOException {
        Headers h = ex.getResponseHeaders();
        h.set("Content-Type", "application/json; charset=utf-8");
        h.set("Access-Control-Allow-Origin", "*");
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private void send(HttpExchange ex, int code, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        ex.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private String contentType(String path) {
        if (path.endsWith(".html")) return "text/html; charset=utf-8";
        if (path.endsWith(".css")) return "text/css; charset=utf-8";
        if (path.endsWith(".js")) return "application/javascript; charset=utf-8";
        if (path.endsWith(".png")) return "image/png";
        if (path.endsWith(".svg")) return "image/svg+xml; charset=utf-8";
        return "application/octet-stream";
    }

    private String urlDecode(String s) {
        return URLDecoder.decode(s, StandardCharsets.UTF_8);
    }
}
