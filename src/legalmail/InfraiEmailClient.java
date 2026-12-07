package legalmail;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public final class InfraiEmailClient {
    private static final URI SEND = URI.create("https://api.infrai.cc/v1/email/send");
    private final HttpClient http;
    private final String key;

    public InfraiEmailClient(String key) {
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        this.key = key;
    }

    public String send(String to, String subject, String body) throws IOException, InterruptedException {
        if (key == null || key.isBlank()) throw new IllegalStateException("INFRAI_API_KEY is required");
        String json = "{\"to\":\"" + quote(to) + "\",\"subject\":\"" + quote(subject)
                + "\",\"body\":\"" + quote(body) + "\",\"html\":\"" + quote("<p>" + body + "</p>") + "\"}";
        for (int attempt = 0; attempt < 3; attempt++) {
            HttpRequest request = HttpRequest.newBuilder(SEND).timeout(Duration.ofSeconds(20))
                    .header("Authorization", "Bearer " + key).header("Content-Type", "application/json")
                    .method("POST", HttpRequest.BodyPublishers.ofString(json)).build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            String envelope = response.body();
            if (envelope.contains("\"ok\":true")) return value(envelope, "message_id");
            if (response.statusCode() == 429 && attempt < 2) {
                String retryAfter = response.headers().firstValue("Retry-After").orElse("");
                long seconds = retryAfter.isBlank() ? 1L << attempt : Long.parseLong(retryAfter);
                Thread.sleep(seconds * 1000L);
                continue;
            }
            throw new IOException("Infrai email rejected: " + value(envelope, "code"));
        }
        throw new IOException("Infrai email request did not complete");
    }

    private static String value(String json, String field) {
        String marker = "\"" + field + "\":\"";
        int start = json.indexOf(marker);
        if (start < 0) return "";
        int from = start + marker.length();
        int end = json.indexOf('"', from);
        return end < 0 ? "" : json.substring(from, end);
    }

    private static String quote(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }
}
