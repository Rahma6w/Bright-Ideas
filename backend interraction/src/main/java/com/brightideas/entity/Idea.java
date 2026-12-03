package com.brightideas.entity;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * An idea (the "Post" of the architecture diagram).
 *
 * The reaction and reply counters are stored on the document and updated with atomic $inc operations,
 * so the feed can be sorted and paginated by the database. "engagement" is derived:
 * fire + ice + 2 x replies (see FeedRanking).
 */
@Document(collection = "ideas")
@CompoundIndex(name = "category_createdAt", def = "{'category': 1, 'createdAt': -1}")
@CompoundIndex(name = "engagement_createdAt", def = "{'engagement': -1, 'createdAt': -1}")
public class Idea {

    @Id
    private String id;

    @Indexed
    private String authorId;

    /** Copy of the author's name, only used to build searchText. */
    private String authorName;

    private Category category;
    private Instant createdAt = Instant.now();
    private String title;
    private String description;
    private Media media;

    private long fireCount;
    private long iceCount;
    private long replyCount;
    private long engagement;

    /** Lower-cased, accent-free "title description author category" used by the search box. */
    private String searchText;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getAuthorId() { return authorId; }
    public void setAuthorId(String authorId) { this.authorId = authorId; }

    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Media getMedia() { return media; }
    public void setMedia(Media media) { this.media = media; }

    public long getFireCount() { return fireCount; }
    public void setFireCount(long fireCount) { this.fireCount = fireCount; }

    public long getIceCount() { return iceCount; }
    public void setIceCount(long iceCount) { this.iceCount = iceCount; }

    public long getReplyCount() { return replyCount; }
    public void setReplyCount(long replyCount) { this.replyCount = replyCount; }

    public long getEngagement() { return engagement; }
    public void setEngagement(long engagement) { this.engagement = engagement; }

    public String getSearchText() { return searchText; }
    public void setSearchText(String searchText) { this.searchText = searchText; }
}
