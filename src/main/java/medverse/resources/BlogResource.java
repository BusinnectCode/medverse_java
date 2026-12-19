package medverse.resources;

import medverse.MedverseClient;
import medverse.Json;
import medverse.schemas.Page;
import medverse.schemas.PublishedBlog;

public final class BlogResource {
    private final MedverseClient client;

    public BlogResource(MedverseClient client) { this.client = client; }

    /** Lists published articles. Pass null for what you leave out. */
    public Page<PublishedBlog> list(String title, String category, String language, Integer skip, Integer limit) {
        String q = MedverseClient.query("title", title, "category", category, "language", language, "skip", skip, "limit", limit);
        return Page.of(PublishedBlog.class, client.json("GET", "/api/v1/client/admin/blog/list" + q, null));
    }

    /** Reads one published article, or null when there is none with this slug. */
    public PublishedBlog get(String slug) {
        Object raw = client.json("GET", "/api/v1/client/admin/blog" + MedverseClient.query("slug", slug), null);
        return raw == null ? null : Json.read(PublishedBlog.class, raw);
    }
}
