package medverse;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

class ClientTest extends MockServer {
    @Test
    void needsAToken() {
        assertThrows(IllegalArgumentException.class, () -> MedverseClient.createClient("", null));
    }

    @Test
    void apiErrorCarriesStatusMessageAndBody() throws Exception {
        MedverseClient c = mock(402, "{\"detail\":\"An active paid membership is required\"}");
        MedverseApiError e = assertThrows(MedverseApiError.class, () -> c.account.me());
        assertEquals(402, e.getStatus());
        assertEquals("An active paid membership is required", e.getMessage());
        assertTrue(e.getBody().contains("detail"));
    }

    @Test
    void account() throws Exception {
        assertEquals("someone", mock(200, "{\"username\":\"someone\"}").account.me().username);
        assertEquals("GET /api/v1/client/me", line);
        assertEquals("test-token", token);
        var list = mock(200, page("{\"name\":\"founders\",\"total_members\":3,\"allowed_tags\":[\"ai\"]}")).account.communities(null, 5);
        assertEquals(3, list.list.get(0).totalMembers);
        assertEquals("ai", list.list.get(0).allowedTags.get(0));
        assertEquals("GET /api/v1/client/community/list?limit=5", line);
        mock(204, "").account.revokeToken();
        assertEquals("DELETE /api/v1/client/api-token", line);
    }

    @Test
    void liveSmokeTestReadOnly() {
        String token = System.getenv("MEDVERSE_TEST_TOKEN");
        Assumptions.assumeTrue(token != null && !token.isEmpty(), "MEDVERSE_TEST_TOKEN not set");
        assertNotNull(MedverseClient.createClient(token, null).account.me().username);
    }
}
