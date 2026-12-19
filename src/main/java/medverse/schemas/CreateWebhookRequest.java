package medverse.schemas;

import java.util.List;

public class CreateWebhookRequest {
    public String name;
    public String url;
    /** Event names from the webhook guide, such as COMMENT_CREATED. */
    public List<String> eventTypes;
    /** Left out, the endpoint is active. */
    public Boolean isActive;
}
