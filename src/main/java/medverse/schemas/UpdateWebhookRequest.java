package medverse.schemas;

import java.util.List;

public class UpdateWebhookRequest {
    public String name;
    public String url;
    public List<String> eventTypes;
    public Boolean isActive;
}
