package medverse;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.UUID;

/** Builds a multipart form. */
public final class Multipart {
    private final String boundary = "medverse" + UUID.randomUUID();
    private final ByteArrayOutputStream body = new ByteArrayOutputStream();

    /** Adds a field, unless the value is null. A collection is written as a JSON array. */
    public Multipart field(String name, Object value) {
        if (value != null) part("name=\"" + name + "\"", (value instanceof Collection ? Json.write(value) : value.toString()).getBytes(StandardCharsets.UTF_8));
        return this;
    }

    public Multipart file(String name, String filename, String mimeType, byte[] data) {
        String type = mimeType == null ? "application/octet-stream" : mimeType;
        part("name=\"" + name + "\"; filename=\"" + filename.replaceAll("[\"\r\n]", "") + "\"\r\nContent-Type: " + type, data);
        return this;
    }

    private void part(String head, byte[] data) {
        write(("--" + boundary + "\r\nContent-Disposition: form-data; " + head + "\r\n\r\n").getBytes(StandardCharsets.UTF_8));
        write(data);
        write("\r\n".getBytes(StandardCharsets.UTF_8));
    }

    private void write(byte[] data) { body.write(data, 0, data.length); }

    /** Sends the form and returns the parsed answer. */
    public Object post(MedverseClient client, String path) {
        write(("--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
        return client.send("POST", path, body.toByteArray(), "multipart/form-data; boundary=" + boundary);
    }
}
