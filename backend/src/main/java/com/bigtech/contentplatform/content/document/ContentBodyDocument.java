package com.bigtech.contentplatform.content.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "content_bodies")
public class ContentBodyDocument {
    @Id
    private String id;

    @Indexed(unique = true)
    private Long contentId;

    private String body;
    private List<String> tags = new ArrayList<String>();
    private Instant updatedAt;

    public ContentBodyDocument() {
    }

    public ContentBodyDocument(Long contentId, String body, List<String> tags) {
        this.id = String.valueOf(contentId);
        this.contentId = contentId;
        this.body = body;
        this.tags = tags == null ? new ArrayList<String>() : tags;
        this.updatedAt = Instant.now();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Long getContentId() {
        return contentId;
    }

    public void setContentId(Long contentId) {
        this.contentId = contentId;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}

