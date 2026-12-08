import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Website for the DNS Lookup Simulator.
 * Uses the JDK's built-in HTTP server - no extra libraries needed.
 * Run this class, then open  http://localhost:8080
 */
public class WebServer {

    private static final DNSService dns = new DNSService();
    // Which website may call this API (GitHub Pages). "*" = any site.
    private static final String CORS_ORIGIN = System.getenv().getOrDefault("CORS_ORIGIN", "*");

    private interface Handler {
        String handle(Map<String, String> params) throws Exception;
    }

    public static void main(String[] args) throws Exception {
        // In Docker, MySQL may still be starting: retry for about 2 minutes.
        for (int attempt = 1; ; attempt++) {
            try {
                dns.loadTree();
                break;
            } catch (Exception e) {
                if (attempt >= 40) throw e;
                System.out.println("Waiting for MySQL (" + attempt + "/40): " + e.getMessage());
                Thread.sleep(3000);
            }
        }

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/", ex -> {
            if (!ex.getRequestURI().getPath().equals("/")) {
                send(ex, 404, "text/plain; charset=utf-8", "Not found");
                return;
            }
            send(ex, 200, "text/html; charset=utf-8", WebPage.HTML);
        });

        server.createContext("/api/lookup", ex -> api(ex, p -> {
            String d = p.getOrDefault("domain", "").trim().toLowerCase();
            if (!d.matches("[a-z0-9]([a-z0-9-]*[a-z0-9])?(\\.[a-z0-9]([a-z0-9-]*[a-z0-9])?)+")) {
                throw new IllegalArgumentException("Enter a valid domain, e.g. www.google.com");
            }
            long t = System.nanoTime();
            String[] r = dns.resolve(d);
            double ms = (System.nanoTime() - t) / 1_000_000.0;
            return "{\"domain\":\"" + d + "\",\"result\":\"" + r[0] + "\",\"ip\":"
                    + (r[1] == null ? "null" : "\"" + r[1] + "\"")
                    + ",\"ms\":" + String.format(Locale.US, "%.2f", ms) + "}";
        }));

        server.createContext("/api/add", ex -> api(ex, p -> {
            String d = p.getOrDefault("domain", "").trim().toLowerCase();
            String ip = p.getOrDefault("ip", "").trim();
            if (!d.matches("[a-z0-9]([a-z0-9-]*[a-z0-9])?(\\.[a-z0-9]([a-z0-9-]*[a-z0-9])?)+")) {
                throw new IllegalArgumentException("Invalid domain name");
            }
            if (!validIp(ip)) {
                throw new IllegalArgumentException("Invalid IPv4 address");
            }
            dns.addRecord(d, ip);
            return "{\"ok\":true}";
        }));

        server.createContext("/api/tree", ex -> api(ex, p -> dns.treeJson()));
        server.createContext("/api/cache", ex -> api(ex, p -> dns.cacheJson()));
        server.createContext("/api/log", ex -> api(ex, p -> {
            int limit = 50;
            try {
                limit = Math.max(1, Math.min(50, Integer.parseInt(p.getOrDefault("limit", "50"))));
            } catch (NumberFormatException ignored) {
            }
            return dns.logJson(limit);     // ESP32 asks for /api/log?limit=5
        }));
        server.createContext("/api/stats", ex -> api(ex, p -> dns.statsJson()));
        server.createContext("/api/clear-cache", ex -> api(ex, p -> {
            dns.clearCache();
            return "{\"ok\":true}";
        }));

        server.start();
        System.out.println("DNS Lookup Simulator website running at  http://localhost:8080");
    }

    private static boolean validIp(String ip) {
        if (!ip.matches("\\d{1,3}(\\.\\d{1,3}){3}")) return false;
        for (String part : ip.split("\\.")) {
            if (Integer.parseInt(part) > 255) return false;
        }
        return true;
    }

    private static void api(HttpExchange ex, Handler h) throws IOException {
        if ("OPTIONS".equals(ex.getRequestMethod())) {   // browser CORS pre-check
            send(ex, 200, "text/plain; charset=utf-8", "");
            return;
        }
        try {
            Map<String, String> params = parse(ex.getRequestURI().getRawQuery());
            if ("POST".equals(ex.getRequestMethod())) {
                String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                params.putAll(parse(body));
            }
            send(ex, 200, "application/json; charset=utf-8", h.handle(params));
        } catch (IllegalArgumentException e) {
            send(ex, 400, "application/json; charset=utf-8", errorJson(e.getMessage()));
        } catch (Exception e) {
            send(ex, 500, "application/json; charset=utf-8", errorJson(String.valueOf(e.getMessage())));
        }
    }

    private static String errorJson(String msg) {
        return "{\"error\":\"" + msg.replace("\\", "\\\\").replace("\"", "'") + "\"}";
    }

    private static Map<String, String> parse(String s) {
        Map<String, String> map = new HashMap<>();
        if (s == null || s.isEmpty()) return map;
        for (String pair : s.split("&")) {
            String[] kv = pair.split("=", 2);
            String k = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String v = kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
            map.put(k, v);
        }
        return map;
    }

    private static void send(HttpExchange ex, int code, String type, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", type);
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", CORS_ORIGIN);
        ex.getResponseHeaders().set("Access-Control-Allow-Headers", "*");
        ex.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        ex.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }
}
