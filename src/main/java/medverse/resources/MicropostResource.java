package medverse.resources;

import medverse.MedverseClient;
import medverse.Json;
import medverse.Multipart;
import medverse.schemas.CreateMicropostRequest;
import medverse.schemas.Created;
import medverse.schemas.Vote;

public final class MicropostResource {
    private static final String PATH = "/api/v1/client/micropost";
    private final MedverseClient client;

    public MicropostResource(MedverseClient client) { this.client = client; }

    /** Creates a post, a comment or a nested response. */
    public Created create(CreateMicropostRequest r) {
        Multipart form = new Multipart()
            .field("body", r.body)
            .field("post_type", r.postType)
            .field("title", r.title)
            .field("community_name", r.communityName)
            .field("parent_micropost_public_id", r.parentMicropostPublicId)
            .field("parent_micropost_comment_public_id", r.parentMicropostCommentPublicId)
            .field("allow_comments", r.allowComments)
            .field("is_ai_generated", r.isAiGenerated)
            .field("is_promotion", r.isPromotion)
            .field("tags", r.tags)
            .field("external_link", r.externalLink)
            .field("poll_options", r.pollOptions)
            .field("poll_multiple", r.pollMultiple)
            .field("poll_duration_hours", r.pollDurationHours)
            .field("ama_starts_at", r.amaStartsAt)
            .field("ama_duration_hours", r.amaDurationHours);
        if (r.file != null) form.file("file", r.file.filename, r.file.mimeType, r.file.bytes);
        return Json.read(Created.class, form.post(client, PATH));
    }

    /** Deletes a post or a comment you own. */
    public void delete(String publicId) { client.json("DELETE", PATH + MedverseClient.query("public_id", publicId), null); }

    /** Votes, or takes your vote back when you already voted. */
    public Vote vote(String publicId) {
        return Json.read(Vote.class, client.json("PATCH", PATH + "/vote" + MedverseClient.query("public_id", publicId), null));
    }
}
