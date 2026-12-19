package medverse.schemas;

import java.util.List;

/** Only body is needed on a comment. A post also needs a title. Fields left null are not sent. */
public class CreateMicropostRequest {
    public String body;
    public String title;
    public PostType postType = PostType.TEXT;
    public String communityName;
    /** The post this comments on. */
    public String parentMicropostPublicId;
    /** The comment this responds to, sent together with the post's id. */
    public String parentMicropostCommentPublicId;
    /** Left out, comments are on. */
    public Boolean allowComments;
    public Boolean isAiGenerated;
    public Boolean isPromotion;
    /** Up to three keys from the fixed tag list in the API guide. */
    public List<String> tags;
    /** The address of a LINK post. */
    public String externalLink;
    /** Two to six options of a POLL post. */
    public List<String> pollOptions;
    public Boolean pollMultiple;
    public Integer pollDurationHours;
    /** RFC 3339 start time of an AMA post. Left out, it starts now. */
    public String amaStartsAt;
    public Integer amaDurationHours;
    public FilePayload file;
}
