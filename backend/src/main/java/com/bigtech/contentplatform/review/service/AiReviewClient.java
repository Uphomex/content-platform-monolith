package com.bigtech.contentplatform.review.service;

import com.bigtech.contentplatform.content.entity.ContentEntity;

import java.util.List;

public interface AiReviewClient {
    String submit(ContentEntity content, String body, List<String> tags);
}

