package medverse.schemas;

import java.util.Map;

public class WebhookDelivery {
    public String id;
    public String endpointId;
    public String eventId;
    public String eventType;
    /** The JSON body that was sent. */
    public Map<String, Object> payload;
    public Integer responseStatusCode;
    public String responseBody;
    public int attemptCount;
    public String dispatchedAt;
    public String succeededAt;
    public String failedAt;
    public String lastError;
}
