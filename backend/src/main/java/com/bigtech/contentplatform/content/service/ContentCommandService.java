package com.bigtech.contentplatform.content.service;

import com.bigtech.contentplatform.common.BusinessException;
import com.bigtech.contentplatform.content.document.ContentBodyDocument;
import com.bigtech.contentplatform.content.dto.CreateContentRequest;
import com.bigtech.contentplatform.content.dto.UpdateContentRequest;
import com.bigtech.contentplatform.content.entity.ContentEntity;
import com.bigtech.contentplatform.content.entity.ContentStatus;
import com.bigtech.contentplatform.content.repository.ContentBodyRepository;
import com.bigtech.contentplatform.content.repository.ContentRepository;
import com.bigtech.contentplatform.event.PlatformEventPublisher;
import com.bigtech.contentplatform.review.service.ReviewService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class ContentCommandService {
    private final ContentRepository contentRepository;
    private final ContentBodyRepository bodyRepository;
    private final ContentIndexService contentIndexService;
    private final ReviewService reviewService;
    private final PlatformEventPublisher eventPublisher;

    public ContentCommandService(ContentRepository contentRepository,
                                 ContentBodyRepository bodyRepository,
                                 ContentIndexService contentIndexService,
                                 ReviewService reviewService,
                                 PlatformEventPublisher eventPublisher) {
        this.contentRepository = contentRepository;
        this.bodyRepository = bodyRepository;
        this.contentIndexService = contentIndexService;
        this.reviewService = reviewService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public ContentEntity create(CreateContentRequest request) {
        ContentEntity content = new ContentEntity();
        content.setAuthorId(request.getAuthorId());
        content.setTitle(request.getTitle());
        content.setSummary(request.getSummary());
        content.setCoverUrl(request.getCoverUrl());
        content.setStatus(ContentStatus.DRAFT);
        ContentEntity saved = contentRepository.save(content);

        ContentBodyDocument body = new ContentBodyDocument(saved.getId(), request.getBody(), request.getTags());
        bodyRepository.save(body);
        eventPublisher.publishContentChanged(saved.getId(), "CREATED");

        if (request.isPublishNow()) {
            return submitForReview(saved.getId(), saved.getAuthorId());
        }
        return saved;
    }

    @Transactional
    public ContentEntity update(Long contentId, UpdateContentRequest request) {
        ContentEntity content = findOwnedContent(contentId, request.getEditorId());
        ensureEditable(content);
        content.setTitle(request.getTitle());
        content.setSummary(request.getSummary());
        content.setCoverUrl(request.getCoverUrl());
        content.setReviewMessage(null);
        content.setStatus(request.isSubmitReview() ? ContentStatus.PENDING_REVIEW : ContentStatus.DRAFT);

        ContentBodyDocument body = bodyRepository.findByContentId(contentId)
                .orElse(new ContentBodyDocument(contentId, request.getBody(), request.getTags()));
        body.setBody(request.getBody());
        body.setTags(request.getTags());
        body.setUpdatedAt(Instant.now());
        bodyRepository.save(body);

        if (request.isSubmitReview()) {
            reviewService.submit(content, body);
            contentIndexService.remove(contentId);
            eventPublisher.publishContentChanged(contentId, "SUBMITTED_REVIEW");
        } else {
            contentIndexService.remove(contentId);
            eventPublisher.publishContentChanged(contentId, "UPDATED_DRAFT");
        }
        return contentRepository.save(content);
    }

    @Transactional
    public ContentEntity submitForReview(Long contentId, Long authorId) {
        ContentEntity content = findOwnedContent(contentId, authorId);
        if (content.getStatus() == ContentStatus.DELETED) {
            throw new BusinessException("deleted content cannot be reviewed");
        }
        ContentBodyDocument body = bodyRepository.findByContentId(contentId)
                .orElseThrow(() -> new BusinessException("content body not found"));
        content.setStatus(ContentStatus.PENDING_REVIEW);
        content.setReviewMessage("waiting for AI audit callback");
        ContentEntity saved = contentRepository.save(content);
        reviewService.submit(saved, body);
        contentIndexService.remove(contentId);
        eventPublisher.publishContentChanged(contentId, "SUBMITTED_REVIEW");
        return saved;
    }

    @Transactional
    public void delete(Long contentId, Long operatorId) {
        ContentEntity content = findOwnedContent(contentId, operatorId);
        content.setStatus(ContentStatus.DELETED);
        content.setDeletedAt(Instant.now());
        contentRepository.save(content);
        contentIndexService.remove(contentId);
        eventPublisher.publishContentChanged(contentId, "DELETED");
    }

    private ContentEntity findOwnedContent(Long contentId, Long operatorId) {
        ContentEntity content = contentRepository.findByIdAndDeletedAtIsNull(contentId)
                .orElseThrow(() -> new BusinessException("content not found"));
        if (!content.getAuthorId().equals(operatorId)) {
            throw new BusinessException("only author can edit this content in demo project");
        }
        return content;
    }

    private void ensureEditable(ContentEntity content) {
        if (content.getStatus() == ContentStatus.PENDING_REVIEW) {
            throw new BusinessException("content is under review, please wait for callback result");
        }
        if (content.getStatus() == ContentStatus.DELETED) {
            throw new BusinessException("deleted content cannot be edited");
        }
    }
}

