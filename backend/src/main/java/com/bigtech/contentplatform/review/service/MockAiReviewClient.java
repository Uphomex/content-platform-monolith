package com.bigtech.contentplatform.review.service;

import com.bigtech.contentplatform.content.entity.ContentEntity;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
public class MockAiReviewClient implements AiReviewClient {

    @Override
    public String submit(ContentEntity content, String body, List<String> tags) {
        return "mock-" + content.getId() + "-" + Instant.now().toEpochMilli();
    }
}

