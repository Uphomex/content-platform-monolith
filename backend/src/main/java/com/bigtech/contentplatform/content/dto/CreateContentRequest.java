package com.bigtech.contentplatform.content.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

public class CreateContentRequest {
    @NotNull
    private Long authorId;

    @NotBlank
    @Size(max = 160)
    private String title;

    @Size(max = 500)
    private String summary;

    @Size(max = 500)
    private String coverUrl;

    @NotBlank
    private String body;

    private List<String> tags = new ArrayList<String>();

    private boolean publishNow;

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

    public boolean isPublishNow() {
        return publishNow;
    }

    public void setPublishNow(boolean publishNow) {
        this.publishNow = publishNow;
    }
}

