package medverse;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class BlogTest extends MockServer {
    static final String BLOG = "{\"id\":\"" + ID + "\",\"title\":\"T\",\"slug\":\"t\",\"body\":\"B\",\"category\":\"GUIDE\",\"cover\":null,\"is_featured\":true,"
        + "\"status\":\"DRAFT\",\"vote_count\":2,\"author\":{\"username\":\"someone\",\"is_verified\":true}}";

    @Test
    void publishedArticlesAreListedAndReadBySlug() throws Exception {
        var row = mock(200, page(BLOG)).blog.list(null, "GUIDE", "EN", null, 5).list.get(0);
        assertEquals("GET /api/v1/client/admin/blog/list?category=GUIDE&language=EN&limit=5", line);
        assertTrue(row.isFeatured && row.author.isVerified);
        assertEquals(2, row.voteCount);
        assertNull(row.cover);
        assertNull(mock(200, "null").blog.get("none"));
        assertEquals("GET /api/v1/client/admin/blog?slug=none", line);
    }
}
