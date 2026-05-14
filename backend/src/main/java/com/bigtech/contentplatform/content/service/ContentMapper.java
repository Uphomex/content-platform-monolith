package com.bigtech.contentplatform.content.service;

import com.bigtech.contentplatform.content.document.ContentBodyDocument;
import com.bigtech.contentplatform.content.dto.ContentDetailResponse;
import com.bigtech.contentplatform.content.entity.ContentEntity;
import com.bigtech.contentplatform.content.repository.ContentBodyRepository;
import com.bigtech.contentplatform.interaction.service.InteractionService;
import org.springframework.stereotype.Component;

@Component
public class ContentMapper {
    private final ContentBodyRepository bodyRepository;
    private final InteractionService interactionService;

    public ContentMapper(ContentBodyRepository bodyRepository, InteractionService interactionService) {
        this.bodyRepository = bodyRepository;
        this.interactionService = interactionService;
    }

    public ContentDetailResponse toDetail(ContentEntity content) {
        ContentBodyDocument body = bodyRepository.findByContentId(content.getId()).orElse(null);
        ContentDetailResponse response = new ContentDetailResponse();
        response.setId(content.getId());
        response.setAuthorId(content.getAuthorId());
        response.setTitle(content.getTitle());
        response.setSummary(content.getSummary());
        response.setCoverUrl(content.getCoverUrl());
        response.setStatus(content.getStatus());
        response.setReviewMessage(content.getReviewMessage());
        response.setPublishedAt(content.getPublishedAt());
        response.setUpdatedAt(content.getUpdatedAt());
        response.setBody(body == null ? "" : body.getBody());
        response.setTags(body == null ? null : body.getTags());
        response.setStats(interactionService.getStats(content.getId(), null));
        return response;
    }
}

