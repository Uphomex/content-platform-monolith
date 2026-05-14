package com.bigtech.contentplatform.review.service;

import com.bigtech.contentplatform.common.BusinessException;
import com.bigtech.contentplatform.content.document.ContentBodyDocument;
import com.bigtech.contentplatform.content.entity.ContentEntity;
import com.bigtech.contentplatform.content.entity.ContentStatus;
import com.bigtech.contentplatform.content.repository.ContentBodyRepository;
import com.bigtech.contentplatform.content.repository.ContentRepository;
import com.bigtech.contentplatform.content.service.ContentIndexService;
import com.bigtech.contentplatform.event.PlatformEventPublisher;
import com.bigtech.contentplatform.review.dto.ReviewCallbackRequest;
import com.bigtech.contentplatform.review.dto.ReviewTaskResponse;
import com.bigtech.contentplatform.review.entity.ReviewTaskEntity;
import com.bigtech.contentplatform.review.entity.ReviewTaskStatus;
import com.bigtech.contentplatform.review.repository.ReviewTaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

@Service
public class ReviewService {
    private final ReviewTaskRepository reviewTaskRepository;
    private final ContentRepository contentRepository;
    private final ContentBodyRepository bodyRepository;
    private final ContentIndexService contentIndexService;
    private final AiReviewClient aiReviewClient;
    private final PlatformEventPublisher eventPublisher;

    public ReviewService(ReviewTaskRepository reviewTaskRepository,
                         ContentRepository contentRepository,
                         ContentBodyRepository bodyRepository,
                         ContentIndexService contentIndexService,
                         AiReviewClient aiReviewClient,
                         PlatformEventPublisher eventPublisher) {
        this.reviewTaskRepository = reviewTaskRepository;
        this.contentRepository = contentRepository;
        this.bodyRepository = bodyRepository;
        this.contentIndexService = contentIndexService;
        this.aiReviewClient = aiReviewClient;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public ReviewTaskEntity submit(ContentEntity content, ContentBodyDocument bodyDocument) {
        String requestId = aiReviewClient.submit(content, bodyDocument.getBody(), bodyDocument.getTags());
        ReviewTaskEntity task = new ReviewTaskEntity();
        task.setContentId(content.getId());
        task.setRequestId(requestId);
        task.setStatus(ReviewTaskStatus.PENDING);
        return reviewTaskRepository.save(task);
    }

    @Transactional
    public ContentEntity handleCallback(ReviewCallbackRequest request) {
        ReviewTaskEntity task = reviewTaskRepository.findByRequestId(request.getRequestId())
                .orElseThrow(() -> new BusinessException("review request not found"));
        if (!task.getContentId().equals(request.getContentId())) {
            throw new BusinessException("callback contentId does not match review task");
        }
        ContentEntity content = contentRepository.findByIdAndDeletedAtIsNull(request.getContentId())
                .orElseThrow(() -> new BusinessException("content not found"));
        if (task.getStatus() != ReviewTaskStatus.PENDING) {
            return content;
        }

        task.setRiskScore(request.getRiskScore());
        task.setReason(request.getReason());
        task.setLabels(joinLabels(request));
        task.setFinishedAt(Instant.now());

        if (request.isPassed()) {
            task.setStatus(ReviewTaskStatus.PASS);
            content.setStatus(ContentStatus.APPROVED);
            content.setReviewMessage("AI audit passed, score=" + request.getRiskScore());
            content.setPublishedAt(Instant.now());
            ContentBodyDocument body = bodyRepository.findByContentId(content.getId())
                    .orElseThrow(() -> new BusinessException("content body not found"));
            contentIndexService.index(content, body);
            eventPublisher.publishContentChanged(content.getId(), "APPROVED");
        } else {
            task.setStatus(ReviewTaskStatus.REJECT);
            content.setStatus(ContentStatus.REJECTED);
            content.setReviewMessage(request.getReason());
            contentIndexService.remove(content.getId());
            eventPublisher.publishContentChanged(content.getId(), "REJECTED");
        }
        reviewTaskRepository.save(task);
        return contentRepository.save(content);
    }

    @Transactional(readOnly = true)
    public List<ReviewTaskResponse> latestTasks(Long contentId) {
        List<ReviewTaskResponse> responses = new ArrayList<ReviewTaskResponse>();
        for (ReviewTaskEntity task : reviewTaskRepository.findTop5ByContentIdOrderByCreatedAtDesc(contentId)) {
            responses.add(toResponse(task));
        }
        return responses;
    }

    private ReviewTaskResponse toResponse(ReviewTaskEntity task) {
        ReviewTaskResponse response = new ReviewTaskResponse();
        response.setId(task.getId());
        response.setContentId(task.getContentId());
        response.setRequestId(task.getRequestId());
        response.setStatus(task.getStatus());
        response.setReason(task.getReason());
        response.setLabels(task.getLabels());
        response.setRiskScore(task.getRiskScore());
        response.setCreatedAt(task.getCreatedAt());
        response.setFinishedAt(task.getFinishedAt());
        return response;
    }

    private String joinLabels(ReviewCallbackRequest request) {
        StringJoiner joiner = new StringJoiner(",");
        if (request.getLabels() != null) {
            for (String label : request.getLabels()) {
                joiner.add(label);
            }
        }
        return joiner.toString();
    }
}
