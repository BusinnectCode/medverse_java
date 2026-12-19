package medverse;

import medverse.resources.AccountResource;
import medverse.resources.BlogResource;
import medverse.resources.ChatResource;
import medverse.resources.MicropostResource;
import medverse.resources.WebhookResource;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Medverse SDK. Create it on a server; the token stays there. */
public final class MedverseClient {
    public static final String DEFAULT_BASE_URL = "https://api.medverse.com";

    private final String apiToken;
    private final String baseUrl;
    private final HttpClient http;
    public final AccountResource account = new AccountResource(this);
    public final BlogResource blog = new BlogResource(this);
    public final ChatResource chat = new ChatResource(this);
    public final MicropostResource micropost = new MicropostResource(this);
    public final WebhookResource webhook = new WebhookResource(this);

    public MedverseClient(String baseUrl, String apiToken) { this(baseUrl, apiToken, HttpClient.newHttpClient()); }

    public MedverseClient(String baseUrl, String apiToken, HttpClient http) {
        if (apiToken == null || apiToken.isEmpty()) throw new IllegalArgumentException("Medverse needs an apiToken");
        String b = baseUrl == null || baseUrl.isEmpty() ? DEFAULT_BASE_URL : baseUrl;
        while (b.endsWith("/")) b = b.substring(0, b.length() - 1);
        this.baseUrl = b;
        this.apiToken = apiToken;
        this.http = http;
    }

    /** Creates a client. Pass null as baseUrl for the hosted API. */
    public static MedverseClient createClient(String apiToken, String baseUrl) { return new MedverseClient(baseUrl, apiToken); }

    /** Builds a query string from name and value pairs. Values that are null are left out. */
    public static String query(Object... pairs) {
        List<String> q = new ArrayList<>();
        for (int i = 0; i < pairs.length; i += 2) if (pairs[i + 1] != null) q.add(pairs[i] + "=" + enc(pairs[i + 1].toString()));
        return q.isEmpty() ? "" : "?" + String.join("&", q);
    }

    public static String enc(String v) { return URLEncoder.encode(v, StandardCharsets.UTF_8); }

    /** Sends a request with a JSON body, or with none when json is null, and returns the parsed answer. Used by the resources. */
    public Object json(String method, String path, Object json) {
        return send(method, path, json == null ? null : Json.write(json).getBytes(StandardCharsets.UTF_8), json == null ? null : "application/json");
    }

    /** Sends one request and returns the parsed answer, or null when there is none. Used by the resources. */
    public Object send(String method, String path, byte[] body, String contentType) {
        HttpRequest.Builder r = HttpRequest.newBuilder(URI.create(baseUrl + path)).header("USER-API-TOKEN", apiToken);
        if (contentType != null) r.header("Content-Type", contentType);
        r.method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofByteArray(body));
        try {
            HttpResponse<String> res = http.send(r.build(), HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() >= 400) {
                String message = null;
                try { Object e = Json.object(res.body()).get("detail"); message = e == null ? null : e.toString(); } catch (RuntimeException ignored) { }
                throw new MedverseApiError(message != null ? message : "Request failed with " + res.statusCode(), res.statusCode(), res.body());
            }
            return res.body().isEmpty() ? null : Json.parse(res.body());
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }
}
