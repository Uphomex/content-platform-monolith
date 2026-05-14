package com.bigtech.contentplatform.content.service;

import com.bigtech.contentplatform.content.document.ContentBodyDocument;
import com.bigtech.contentplatform.content.document.ContentSearchDocument;
import com.bigtech.contentplatform.content.entity.ContentEntity;
import com.bigtech.contentplatform.content.repository.ContentSearchRepository;
import com.bigtech.contentplatform.interaction.dto.InteractionStatsResponse;
import com.bigtech.contentplatform.interaction.service.InteractionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ContentIndexService {
    private static final Logger log = LoggerFactory.getLogger(ContentIndexService.class);

    private final ContentSearchRepository searchRepository;
    private final InteractionService interactionService;

    public ContentIndexService(ContentSearchRepository searchRepository, InteractionService interactionService) {
        this.searchRepository = searchRepository;
        this.interactionService = interactionService;
    }

    public void index(ContentEntity content, ContentBodyDocument bodyDocument) {
        try {
            InteractionStatsResponse stats = interactionService.getStats(content.getId(), null);
            ContentSearchDocument document = new ContentSearchDocument();
            document.setId(String.valueOf(content.getId()));
            document.setContentId(content.getId());
            document.setAuthorId(content.getAuthorId());
            document.setTitle(content.getTitle());
            document.setSummary(content.getSummary());
            document.setBody(bodyDocument == null ? "" : bodyDocument.getBody());
            document.setTags(bodyDocument == null ? null : bodyDocument.getTags());
            document.setStatus(content.getStatus());
            document.setPublishedAt(content.getPublishedAt());
            document.setLikeCount(stats.getLikeCount());
            document.setFavoriteCount(stats.getFavoriteCount());
            document.setCommentCount(stats.getCommentCount());
            searchRepository.save(document);
        } catch (RuntimeException exception) {
            log.warn("Index content failed, contentId={}", content.getId(), exception);
        }
    }

    public void remove(Long contentId) {
        try {
            searchRepository.deleteById(String.valueOf(contentId));
        } catch (RuntimeException exception) {
            log.warn("Remove index failed, contentId={}", contentId, exception);
        }
    }
}

