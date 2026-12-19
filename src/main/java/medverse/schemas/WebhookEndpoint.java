package medverse.schemas;

import java.util.List;

public class WebhookEndpoint {
    public String id;
    public String name;
    public String url;
    public List<String> eventTypes;
    public boolean isActive;
    /** Only in the answers of create and rotateSecret. */
    public String secret;
    public String createdAt;
    public String updatedAt;
}
