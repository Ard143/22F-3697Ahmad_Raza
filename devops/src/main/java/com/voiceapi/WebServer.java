package com.voiceapi;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.asynchttpclient.AsyncHttpClient;
import org.asynchttpclient.DefaultAsyncHttpClient;
import org.asynchttpclient.Response;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

/**
 * Lightweight web server for the YourVoic Text-to-Speech API.
 * Serves a web UI and proxies API calls + audio downloads.
 */
public class WebServer {

    private static final int PORT = 8080;
    private static final String API_URL = "https://yourvoic.com/api/generate";

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        // Serve the HTML page
        server.createContext("/", exchange -> {
            if ("GET".equals(exchange.getRequestMethod())) {
                String html = loadResource("/static/index.html");
                sendResponse(exchange, 200, "text/html", html.getBytes(StandardCharsets.UTF_8));
            } else {
                sendResponse(exchange, 405, "text/plain", "Method Not Allowed".getBytes());
            }
        });

        // API proxy endpoint
        server.createContext("/api/generate", exchange -> {
            if (!"POST".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "text/plain", "Method Not Allowed".getBytes());
                return;
            }

            try {
                // Read request body from browser
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);

                // Forward to YourVoic API
                AsyncHttpClient client = new DefaultAsyncHttpClient();
                try {
                    Response apiResponse = client.prepare("POST", API_URL)
                            .setHeader("Content-Type", "application/json")
                            .setBody(body)
                            .execute()
                            .toCompletableFuture()
                            .join();

                    String responseBody = apiResponse.getResponseBody();
                    sendResponse(exchange, apiResponse.getStatusCode(), "application/json",
                            responseBody.getBytes(StandardCharsets.UTF_8));
                } finally {
                    client.close();
                }
            } catch (Exception e) {
                String error = "{\"success\":false,\"error\":\"" + e.getMessage().replace("\"", "'") + "\"}";
                sendResponse(exchange, 500, "application/json", error.getBytes(StandardCharsets.UTF_8));
            }
        });

        // Audio download proxy (avoids CORS issues)
        server.createContext("/api/download", exchange -> {
            if (!"POST".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "text/plain", "Method Not Allowed".getBytes());
                return;
            }

            try {
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                JsonObject json = JsonParser.parseString(body).getAsJsonObject();
                String audioUrl = json.get("url").getAsString();

                // Download audio from S3
                URL url = new URL(audioUrl);
                byte[] audioData;
                try (InputStream in = url.openStream();
                     ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
                    audioData = out.toByteArray();
                }

                exchange.getResponseHeaders().set("Content-Type", "audio/mpeg");
                exchange.getResponseHeaders().set("Content-Disposition", "attachment; filename=\"generated_audio.mp3\"");
                exchange.sendResponseHeaders(200, audioData.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(audioData);
                }
            } catch (Exception e) {
                String error = "{\"success\":false,\"error\":\"" + e.getMessage().replace("\"", "'") + "\"}";
                sendResponse(exchange, 500, "application/json", error.getBytes(StandardCharsets.UTF_8));
            }
        });

        server.setExecutor(null);
        server.start();

        System.out.println("╔════════════════════════════════════════════╗");
        System.out.println("║   YourVoic Web Server is running!         ║");
        System.out.println("║   Open: http://localhost:" + PORT + "              ║");
        System.out.println("╚════════════════════════════════════════════╝");
    }

    private static void sendResponse(HttpExchange exchange, int code, String contentType, byte[] body) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(code, body.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(body);
        }
    }

    private static String loadResource(String path) throws IOException {
        try (InputStream is = WebServer.class.getResourceAsStream(path)) {
            if (is == null) throw new FileNotFoundException("Resource not found: " + path);
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
