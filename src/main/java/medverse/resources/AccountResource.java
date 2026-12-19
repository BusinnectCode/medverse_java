package medverse.resources;

import medverse.MedverseClient;
import medverse.Json;
import medverse.schemas.Community;
import medverse.schemas.Me;
import medverse.schemas.Page;

public final class AccountResource {
    private final MedverseClient client;

    public AccountResource(MedverseClient client) { this.client = client; }

    /** The username the token belongs to. */
    public Me me() { return Json.read(Me.class, client.json("GET", "/api/v1/client/me", null)); }

    /** The communities you are a member of. Pass null for what you leave out. */
    public Page<Community> communities(Integer skip, Integer limit) {
        return Page.of(Community.class, client.json("GET", "/api/v1/client/community/list" + MedverseClient.query("skip", skip, "limit", limit), null));
    }

    /** Revokes the token this client uses. Every later call answers 401. */
    public void revokeToken() { client.json("DELETE", "/api/v1/client/api-token", null); }
}
