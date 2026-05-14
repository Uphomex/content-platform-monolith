package com.bigtech.contentplatform.content.dto;

import com.bigtech.contentplatform.content.entity.ContentStatus;
import com.bigtech.contentplatform.interaction.dto.InteractionStatsResponse;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class ContentListItemResponse {
    private Long id;
    private Long authorId;
    private String title;
    private String summary;
    private String coverUrl;
    private List<String> tags = new ArrayList<String>();
    private ContentStatus status;
    private Instant publishedAt;
    private InteractionStatsResponse stats;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getCoverUrl() {
        return coverUrl;
    }

    public void setCoverUrl(String coverUrl) {
        this.coverUrl = coverUrl;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public ContentStatus getStatus() {
        return status;
    }

    public void setStatus(ContentStatus status) {
        this.status = status;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(Instant publishedAt) {
        this.publishedAt = publishedAt;
    }

    public InteractionStatsResponse getStats() {
        return stats;
    }

    public void setStats(InteractionStatsResponse stats) {
        this.stats = stats;
    }
}

