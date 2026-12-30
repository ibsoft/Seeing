package org.ibsoft.updates;

import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/** Small bounded, anonymous HTTPS reader. No redirects, cookies or credentials. */
public final class StoreClient {
    public static final String ORIGIN = "https://myplaystore.pyworld.org";
    public interface Transport { String get(String path) throws Exception; }
    private final Transport transport;
    public StoreClient() { this(path -> request(new URL(ORIGIN + path))); }
    StoreClient(Transport transport) { this.transport = transport; }
    public static class HttpError extends IOException {
        public final int status;
        HttpError(int status) { super("HTTP " + status); this.status = status; }
    }
    static String request(URL url) throws IOException {
        if (!url.getProtocol().equals("https")) throw new IOException("HTTPS required");
        HttpURLConnection c = (HttpURLConnection) url.openConnection();
        c.setConnectTimeout(10000); c.setReadTimeout(10000); c.setInstanceFollowRedirects(false);
        c.setUseCaches(false);
        c.setRequestProperty("Accept", "application/json");
        c.setRequestProperty("User-Agent", "IBSoft-Updater/1.0");
        try {
            int code = c.getResponseCode();
            if (code != 200) throw new HttpError(code);
            if (c.getContentLengthLong() > 262144) throw new IOException("Response too large");
            try (InputStream input = c.getInputStream(); ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[4096]; int n;
                while ((n = input.read(buffer)) != -1) {
                    if (Thread.currentThread().isInterrupted()) throw new IOException("Cancelled");
                    if (bytes.size() + n > 262144) throw new IOException("Response too large");
                    bytes.write(buffer, 0, n);
                }
                return bytes.toString(StandardCharsets.UTF_8.name());
            }
        } finally { c.disconnect(); }
    }
    public Release find(String packageId, String id) throws Exception {
        if (id.matches("[0-9a-f]{64}")) {
            try {
                Release release = new Release(new JSONObject(transport.get("/api/v1/apps/" + id)));
                if (!release.packageId.equals(packageId)) throw new IOException("Package mismatch");
                return release;
            } catch (HttpError e) { if (e.status != 404) throw e; }
        }
        // Discovery is bounded; normal checks use a verified opaque listing ID.
        for (int page = 1; page <= 4; page++) {
            JSONObject data = new JSONObject(transport.get("/api/v1/apps?page=" + page));
            JSONArray items = data.getJSONArray("items");
            if (items.length() > 24) throw new IOException("Invalid page size");
            for (int i = 0; i < items.length(); i++) {
                JSONObject row = items.getJSONObject(i);
                if (packageId.equals(row.optString("package_id"))) return new Release(row);
            }
            if (!data.getBoolean("has_more")) return null;
        }
        throw new IOException("Discovery limit reached");
    }
}
