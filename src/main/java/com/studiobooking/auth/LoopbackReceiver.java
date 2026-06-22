package com.studiobooking.auth;

import com.studiobooking.exception.AuthenticationException;

import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Minimal HTTP server bound to 127.0.0.1:0 (ephemeral port).
 * Waits for one OAuth2 redirect carrying ?code= or ?error=.
 * Uses raw ServerSocket — no external modules required.
 */
public class LoopbackReceiver implements Closeable {

    private static final String SUCCESS_HTML =
        "<!DOCTYPE html><html><head><meta charset=\"UTF-8\">" +
        "<title>Login Berhasil</title>" +
        "<style>body{font-family:sans-serif;text-align:center;padding:80px 20px;" +
        "background:#F0FFF4;}h2{color:#065F46;font-size:2em;}p{color:#374151;}</style>" +
        "</head><body><h2>&#10003; Login Berhasil</h2>" +
        "<p>Silakan tutup tab ini dan kembali ke aplikasi.</p></body></html>";

    private final ServerSocket   serverSocket;
    private final CountDownLatch latch  = new CountDownLatch(1);
    private volatile Map<String, String> receivedParams;

    public LoopbackReceiver() throws IOException {
        // Bind only to loopback — rejects connections from other hosts.
        serverSocket = new ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"));
        Thread acceptor = new Thread(this::acceptLoop, "oauth-loopback");
        acceptor.setDaemon(true);
        acceptor.start();
    }

    public String getRedirectUri() {
        return "http://127.0.0.1:" + serverSocket.getLocalPort();
    }

    /**
     * Blocks until the redirect arrives or {@code timeoutSeconds} elapses.
     * Returns the decoded query parameters from the redirect URL.
     */
    public Map<String, String> awaitParams(long timeoutSeconds)
            throws InterruptedException, AuthenticationException {
        boolean arrived = latch.await(timeoutSeconds, TimeUnit.SECONDS);
        if (!arrived) {
            throw new AuthenticationException(
                "Waktu login habis (" + timeoutSeconds + " detik). Silakan coba lagi.");
        }
        return receivedParams;
    }

    @Override
    public void close() {
        try { serverSocket.close(); } catch (IOException ignored) {}
    }

    // -------------------------------------------------------------------------

    private void acceptLoop() {
        while (latch.getCount() > 0 && !serverSocket.isClosed()) {
            try {
                Socket client = serverSocket.accept();
                // Short read timeout so a half-open connection can't hang indefinitely.
                client.setSoTimeout(5_000);
                try (client) {
                    handleRequest(client);
                }
            } catch (IOException e) {
                if (!serverSocket.isClosed()) {
                    // Transient accept error — keep looping.
                }
            }
        }
    }

    private void handleRequest(Socket client) throws IOException {
        String query = readQueryString(client.getInputStream());
        if (query == null) {
            sendResponse(client.getOutputStream(), 404, "Not Found");
            return;
        }
        Map<String, String> params = parseQuery(query);
        if (params.containsKey("code") || params.containsKey("error")) {
            receivedParams = params;
            sendResponse(client.getOutputStream(), 200, SUCCESS_HTML);
            latch.countDown();
        } else {
            // Browser prefetch / favicon / other — ignore.
            sendResponse(client.getOutputStream(), 404, "Not Found");
        }
    }

    /** Reads the first request line and extracts the raw query string. Returns null on failure. */
    private String readQueryString(InputStream in) throws IOException {
        StringBuilder sb = new StringBuilder(256);
        int c;
        while ((c = in.read()) != -1) {
            if (c == '\n') break;
            sb.append((char) c);
        }
        // Expected: "GET /?code=...&state=... HTTP/1.1"
        String line = sb.toString().trim();
        if (!line.startsWith("GET /")) return null;
        int q = line.indexOf('?');
        int sp = line.lastIndexOf(' ');
        if (q < 0 || sp <= q) return null;
        return line.substring(q + 1, sp);
    }

    private void sendResponse(OutputStream out, int status, String body) throws IOException {
        byte[] bodyBytes = body.getBytes(StandardCharsets.UTF_8);
        String statusText = (status == 200) ? "OK" : "Not Found";
        String header =
            "HTTP/1.1 " + status + " " + statusText + "\r\n" +
            "Content-Type: text/html; charset=utf-8\r\n" +
            "Content-Length: " + bodyBytes.length + "\r\n" +
            "Connection: close\r\n\r\n";
        out.write(header.getBytes(StandardCharsets.UTF_8));
        out.write(bodyBytes);
        out.flush();
    }

    private Map<String, String> parseQuery(String query) {
        Map<String, String> map = new LinkedHashMap<>();
        for (String pair : query.split("&")) {
            int eq = pair.indexOf('=');
            if (eq > 0) {
                try {
                    String key = URLDecoder.decode(pair.substring(0, eq), StandardCharsets.UTF_8);
                    String val = URLDecoder.decode(pair.substring(eq + 1), StandardCharsets.UTF_8);
                    map.put(key, val);
                } catch (IllegalArgumentException ignored) {}
            }
        }
        return map;
    }
}
