package medverse.schemas;

import java.util.List;

public class Community {
    public String id;
    public String name;
    public String displayName;
    public String description;
    public String image;
    /** The profession the community is for, such as PHARMACIST. */
    public String profession;
    public boolean isPrivate;
    public boolean userIsOwner;
    public long totalMembers;
    /** MEMBERS, or MODERATORS when only the owner and moderators may start a post. */
    public String postPolicy;
    /** Empty means every tag may be used. */
    public List<String> allowedTags;
    public String createdAt;
}
