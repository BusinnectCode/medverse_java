package medverse;

import static org.junit.jupiter.api.Assertions.*;

import medverse.schemas.CreateMicropostRequest;
import medverse.schemas.FilePayload;
import medverse.schemas.PostType;
import java.util.List;
import org.junit.jupiter.api.Test;

class MicropostTest extends MockServer {
    static final String CREATED = "{\"public_id\":\"p1\",\"link\":\"/post/p1\"}";

    @Test
    void createSendsAFormAndLeavesOutWhatIsNotSet() throws Exception {
        CreateMicropostRequest r = new CreateMicropostRequest();
        r.title = "Hello";
        r.body = "First post";
        r.tags = List.of("product", "ai");
        r.isPromotion = true;
        assertEquals("p1", mock(201, CREATED).micropost.create(r).publicId);
        assertEquals("POST /api/v1/client/micropost", line);
        assertField("title", "Hello");
        assertField("post_type", "TEXT");
        assertField("tags", "[\"product\",\"ai\"]");
        assertField("is_promotion", "true");
        assertFalse(body.contains("allow_comments"));
    }

    @Test
    void createSendsAFileAndTheParentIds() throws Exception {
        CreateMicropostRequest r = new CreateMicropostRequest();
        r.body = "Nice";
        r.postType = PostType.MEDIA;
        r.parentMicropostPublicId = "p1";
        r.parentMicropostCommentPublicId = "c1";
        r.file = new FilePayload();
        r.file.filename = "a.png";
        r.file.bytes = "abc".getBytes();
        r.file.mimeType = "image/png";
        mock(201, CREATED).micropost.create(r);
        assertField("parent_micropost_public_id", "p1");
        assertField("parent_micropost_comment_public_id", "c1");
        assertTrue(body.contains("name=\"file\"; filename=\"a.png\"\r\nContent-Type: image/png\r\n\r\nabc\r\n"));
    }

    @Test
    void deleteAndVoteNameThePostInTheQuery() throws Exception {
        mock(204, "").micropost.delete("a b");
        assertEquals("DELETE /api/v1/client/micropost?public_id=a+b", line);
        assertTrue(mock(200, "{\"user_voted\":true}").micropost.vote(ID).userVoted);
        assertEquals("PATCH /api/v1/client/micropost/vote?public_id=" + ID, line);
    }

    @Test
    void chatSendsAGroupMessage() throws Exception {
        assertEquals("/chat/thread/7", mock(201, "{\"public_id\":\"m1\",\"link\":\"/chat/thread/7\"}").chat.sendMessage("7", "Say \"hi\"").link);
        assertEquals("POST /api/v1/client/chat/thread/message", line);
        assertEquals("{\"thread_public_id\":\"7\",\"message\":\"Say \\\"hi\\\"\"}", body);
    }
}
