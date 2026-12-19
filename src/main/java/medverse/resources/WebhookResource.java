package medverse.resources;

import medverse.MedverseClient;
import medverse.Json;
import medverse.schemas.CreateWebhookRequest;
import medverse.schemas.UpdateWebhookRequest;
import medverse.schemas.WebhookDelivery;
import medverse.schemas.WebhookEndpoint;
import java.util.List;
import java.util.Map;

public final class WebhookResource {
    private static final String PATH = "/api/v1/client/outbound-webhooks";
    private final MedverseClient client;

    public WebhookResource(MedverseClient client) { this.client = client; }

    private static String one(String id) { return PATH + "/" + MedverseClient.enc(id); }

    public List<WebhookEndpoint> list() { return Json.readList(WebhookEndpoint.class, client.json("GET", PATH, null)); }

    /** The answer holds the signing secret. Store it at once; later reads leave it out. */
    public WebhookEndpoint create(CreateWebhookRequest request) { return Json.read(WebhookEndpoint.class, client.json("POST", PATH, request)); }

    public WebhookEndpoint get(String id) { return Json.read(WebhookEndpoint.class, client.json("GET", one(id), null)); }

    /** Changes only the fields you set. */
    public WebhookEndpoint update(String id, UpdateWebhookRequest changes) {
        return Json.read(WebhookEndpoint.class, client.json("PATCH", one(id), changes));
    }

    public void delete(String id) { client.json("DELETE", one(id), null); }

    /** Lists what was sent to an endpoint. Pass null for what you leave out. */
    public List<WebhookDelivery> deliveries(String id, Integer limit, Integer offset) {
        Object raw = client.json("GET", one(id) + "/deliveries" + MedverseClient.query("limit", limit, "offset", offset), null);
        return Json.readList(WebhookDelivery.class, ((Map<?, ?>) raw).get("list"));
    }

    /** Makes a new signing secret. The old one stops working. */
    public WebhookEndpoint rotateSecret(String id) {
        return Json.read(WebhookEndpoint.class, client.json("POST", one(id) + "/rotate-secret", Map.of()));
    }
}
