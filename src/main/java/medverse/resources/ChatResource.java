package medverse.resources;

import medverse.MedverseClient;
import medverse.Json;
import medverse.schemas.Created;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ChatResource {
    private final MedverseClient client;

    public ChatResource(MedverseClient client) { this.client = client; }

    /** Sends a text message as you to a group you belong to. The id is the one in its address, /chat/thread/{id}. */
    public Created sendMessage(String threadPublicId, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("thread_public_id", threadPublicId);
        body.put("message", message);
        return Json.read(Created.class, client.json("POST", "/api/v1/client/chat/thread/message", body));
    }
}
