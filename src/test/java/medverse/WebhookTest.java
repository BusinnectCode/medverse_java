package medverse;

import static org.junit.jupiter.api.Assertions.*;

import medverse.schemas.CreateWebhookRequest;
import medverse.schemas.UpdateWebhookRequest;
import java.util.List;
import org.junit.jupiter.api.Test;

class WebhookTest extends MockServer {
    static final String PATH = "/api/v1/client/outbound-webhooks";
    static final String HOOK = "{\"id\":\"" + ID + "\",\"name\":\"n\",\"url\":\"https://x.test\",\"event_types\":[\"COMMENT_CREATED\"],\"is_active\":true,\"secret\":\"s\"}";

    @Test
    void listCreateGetUpdateAndDelete() throws Exception {
        assertEquals(List.of("COMMENT_CREATED"), mock(200, "[" + HOOK + "]").webhook.list().get(0).eventTypes);
        assertEquals("GET " + PATH, line);
        CreateWebhookRequest r = new CreateWebhookRequest();
        r.name = "n";
        r.url = "https://x.test";
        r.eventTypes = List.of("COMMENT_CREATED");
        assertEquals("s", mock(201, HOOK).webhook.create(r).secret);
        assertEquals("POST " + PATH, line);
        assertEquals("{\"name\":\"n\",\"url\":\"https://x.test\",\"event_types\":[\"COMMENT_CREATED\"]}", body);
        assertTrue(mock(200, HOOK).webhook.get(ID).isActive);
        assertEquals("GET " + PATH + "/" + ID, line);
        UpdateWebhookRequest u = new UpdateWebhookRequest();
        u.isActive = false;
        mock(200, HOOK).webhook.update(ID, u);
        assertEquals("PATCH " + PATH + "/" + ID, line);
        assertEquals("{\"is_active\":false}", body);
        mock(204, "").webhook.delete(ID);
        assertEquals("DELETE " + PATH + "/" + ID, line);
    }

    @Test
    void deliveriesAndRotateSecret() throws Exception {
        var d = mock(200, "{\"list\":[{\"id\":\"d\",\"payload\":{\"event_id\":\"e\"},\"attempt_count\":1,\"response_status_code\":200}]}").webhook.deliveries(ID, 10, null).get(0);
        assertEquals("GET " + PATH + "/" + ID + "/deliveries?limit=10", line);
        assertEquals("e", d.payload.get("event_id"));
        assertEquals(200, d.responseStatusCode);
        assertEquals(1, d.attemptCount);
        assertEquals("s", mock(200, HOOK).webhook.rotateSecret(ID).secret);
        assertEquals("POST " + PATH + "/" + ID + "/rotate-secret", line);
    }
}
