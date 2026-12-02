package app;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.regex.*;

public class Server {
    static TabManager tabs = new TabManager();
    static Bookmarks bookmarks = new Bookmarks();
    static ClosedTabStack closed = new ClosedTabStack();

    static String esc(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r");
    }

    static String state() {
        StringBuilder b = new StringBuilder("{\"tabs\":[");
        if (tabs.head != null) {
            Tab t = tabs.head;
            do {
                if (b.charAt(b.length() - 1) != '[') b.append(",");
                PageNode c = t.history.current;
                b.append("{\"id\":").append(t.id)
                 .append(",\"active\":").append(t == tabs.current)
                 .append(",\"current\":").append(c == null ? "null" : "\"" + esc(c.url) + "\"")
                 .append(",\"history\":[");
                for (PageNode p = t.history.head; p != null; p = p.next) {
                    if (b.charAt(b.length() - 1) != '[') b.append(",");
                    b.append("{\"url\":\"").append(esc(p.url))
                     .append("\",\"time\":\"").append(p.time)
                     .append("\",\"current\":").append(p == c).append("}");
                }
                b.append("]}");
                t = t.next;
            } while (t != tabs.head);
        }
        b.append("],\"bookmarks\":[");
        for (BookmarkNode p = bookmarks.head; p != null; p = p.next) {
            if (b.charAt(b.length() - 1) != '[') b.append(",");
            b.append("\"").append(esc(p.url)).append("\"");
        }
        b.append("],\"closedTabs\":[");
        for (StackNode p = closed.top; p != null; p = p.next) {
            if (b.charAt(b.length() - 1) != '[') b.append(",");
            PageNode c = p.tab.history.current;
            b.append("{\"id\":").append(p.tab.id)
             .append(",\"current\":").append(c == null ? "null" : "\"" + esc(c.url) + "\"").append("}");
        }
        b.append("]}");
        return b.toString();
    }

    static String body(HttpExchange x) throws IOException {
        return new String(x.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    static String get(String json, String key) {
        String pattern = "\"" + key + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"";
        Matcher m = Pattern.compile(pattern).matcher(json);
        if (!m.find()) return "";
        return m.group(1).replace("\\\"", "\"").replace("\\\\", "\\");
    }

    static void reply(HttpExchange x, int code, String s) throws IOException {
        byte[] bytes = s.getBytes(StandardCharsets.UTF_8);
        x.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        x.getResponseHeaders().set("Cache-Control", "no-store");
        x.sendResponseHeaders(code, bytes.length);
        try (OutputStream out = x.getResponseBody()) { out.write(bytes); }
    }

    static void handle(HttpExchange x) throws IOException {
        String path = x.getRequestURI().getPath();
        if (path.equals("/api/state") && x.getRequestMethod().equals("GET")) {
            reply(x, 200, state());
            return;
        }
        if (!x.getRequestMethod().equals("POST")) {
            reply(x, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }
        String requestBody = body(x);
        String url = get(requestBody, "url");
        if (tabs.current == null && !path.equals("/api/newtab")) { reply(x, 200, state()); return; }

        switch (path) {
            case "/api/visit":
                if (!url.isEmpty()) tabs.current.history.visit(url);
                break;
            case "/api/back": tabs.current.history.back(); break;
            case "/api/forward": tabs.current.history.forward(); break;
            case "/api/newtab": tabs.newTab(); break;
            case "/api/next": tabs.nextTab(); break;
            case "/api/prev": tabs.prevTab(); break;
            case "/api/closetab":
                Tab closedTab = tabs.closeCurrent();
                if (closedTab != null) closed.push(closedTab);
                if (tabs.current == null) tabs.nextId = 1;   // last tab closed: browser is empty
                break;
            case "/api/reopen":
                Tab reopened = closed.pop();
                if (reopened != null) tabs.insert(reopened);
                break;
            case "/api/bookmark":
                if (tabs.current.history.current != null) bookmarks.add(tabs.current.history.current.url);
                break;
            case "/api/unbookmark": bookmarks.remove(url); break;
            case "/api/delete":
                for (PageNode p = tabs.current.history.head; p != null; p = p.next) {
                    if (p.url.equals(url)) { tabs.current.history.remove(p); break; }
                }
                break;
            case "/api/clear": tabs.current.history.clear(); break;
            case "/api/select":
                try {
                    int id = Integer.parseInt(get(requestBody, "id"));
                    if (tabs.head != null) {
                        Tab t = tabs.head;
                        do {
                            if (t.id == id) { tabs.current = t; break; }
                            t = t.next;
                        } while (t != tabs.head);
                    }
                } catch (NumberFormatException ignored) { }
                break;
            default:
                reply(x, 404, "{\"error\":\"Unknown operation\"}");
                return;
        }
        reply(x, 200, state());
    }

    public static void main(String[] args) throws Exception {
        tabs.newTab();
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/", Server::handle);
        server.createContext("/", exchange -> {
            File index = new File("public/index.html");
            if (!index.isFile()) {
                byte[] error = "Application page not found".getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(404, error.length);
                try (OutputStream out = exchange.getResponseBody()) { out.write(error); }
                return;
            }
            byte[] bytes = Files.readAllBytes(index.toPath());
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
            exchange.getResponseHeaders().set("Cache-Control", "no-store");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream out = exchange.getResponseBody()) { out.write(bytes); }
        });
        server.start();
        System.out.println("Linked List Browser Simulator running on port " + port);
    }
}