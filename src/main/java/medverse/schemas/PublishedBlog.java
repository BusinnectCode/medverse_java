package medverse.schemas;

/** A published article, as any reader sees it. The body is empty in a list. */
public class PublishedBlog {
    public String id;
    public String title;
    public String slug;
    public String body;
    public String category;
    public String summary;
    public String cover;
    public boolean isFeatured;
    public boolean isUnlisted;
    public String language;
    public String publishedAt;
    public String updatedAt;
    public long voteCount;
    /** Null when the article is by the platform itself. */
    public BlogAuthor author;
}
