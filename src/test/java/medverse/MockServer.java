package medverse;

import static org.junit.jupiter.api.Assertions.*;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.AfterEach;

/** A local server that answers every call with a fixed status and body and records the last request. */
abstract class MockServer {
    static final String ID = "11111111-2222-3333-4444-555555555555";

    private HttpServer server;
    String line;
    String token;
    String body;

    MedverseClient mock(int status, String answer) throws Exception {
        stop();
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", ex -> {
            body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            token = ex.getRequestHeaders().getFirst("USER-API-TOKEN");
            line = ex.getRequestMethod() + " " + ex.getRequestURI();
            byte[] out = answer.getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(status, status == 204 ? -1 : out.length);
            if (status != 204) ex.getResponseBody().write(out);
            ex.close();
        });
        server.start();
        return MedverseClient.createClient("test-token", "http://127.0.0.1:" + server.getAddress().getPort() + "/");
    }

    static String page(String row) { return "{\"list\":[" + row + "],\"total_list\":1,\"total_pages\":1}"; }

    void assertField(String name, String value) {
        assertTrue(body.contains("name=\"" + name + "\"\r\n\r\n" + value + "\r\n"), () -> name + " missing in " + body);
    }

    @AfterEach
    void stop() { if (server != null) server.stop(0); }
}
