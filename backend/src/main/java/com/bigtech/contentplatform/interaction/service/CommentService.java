package com.bigtech.contentplatform.interaction.service;

import com.bigtech.contentplatform.common.BusinessException;
import com.bigtech.contentplatform.common.PageResponse;
import com.bigtech.contentplatform.content.repository.ContentRepository;
import com.bigtech.contentplatform.interaction.document.CommentDocument;
import com.bigtech.contentplatform.interaction.dto.CommentCreateRequest;
import com.bigtech.contentplatform.interaction.dto.CommentResponse;
import com.bigtech.contentplatform.interaction.repository.CommentRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@Service
public class CommentService {
    private final ContentRepository contentRepository;
    private final CommentRepository commentRepository;
    private final InteractionService interactionService;

    public CommentService(ContentRepository contentRepository,
                          CommentRepository commentRepository,
                          InteractionService interactionService) {
        this.contentRepository = contentRepository;
        this.commentRepository = commentRepository;
        this.interactionService = interactionService;
    }

    @Transactional
    public CommentResponse create(Long contentId, CommentCreateRequest request) {
        contentRepository.findByIdAndDeletedAtIsNull(contentId)
                .orElseThrow(() -> new BusinessException("content not found"));

        CommentDocument comment = new CommentDocument();
        comment.setContentId(contentId);
        comment.setUserId(request.getUserId());
        comment.setParentId(request.getParentId());
        comment.setRootId(resolveRootId(request.getParentId()));
        comment.setBody(request.getBody());
        comment.setLikeCount(0);
        comment.setDeleted(false);
        comment.setCreatedAt(Instant.now());
        CommentDocument saved = commentRepository.save(comment);
        if (saved.getRootId() == null) {
            saved.setRootId(saved.getId());
            saved = commentRepository.save(saved);
        }
        interactionService.increaseCommentCount(contentId);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<CommentResponse> list(Long contentId, String cursor, int size) {
        int pageSize = Math.min(Math.max(size, 1), 50);
        Slice<CommentDocument> slice;
        if (cursor == null || cursor.trim().isEmpty()) {
            slice = commentRepository.findByContentIdAndDeletedFalseOrderByCreatedAtDesc(contentId, PageRequest.of(0, pageSize));
        } else {
            slice = commentRepository.findByContentIdAndDeletedFalseAndCreatedAtLessThanOrderByCreatedAtDesc(
                    contentId, parseCursor(cursor), PageRequest.of(0, pageSize));
        }
        List<CommentResponse> responses = new ArrayList<CommentResponse>();
        for (CommentDocument comment : slice.getContent()) {
            responses.add(toResponse(comment));
        }
        String nextCursor = responses.isEmpty() ? null : responses.get(responses.size() - 1).getCreatedAt().toString();
        return PageResponse.cursor(responses, pageSize, slice.hasNext(), nextCursor);
    }

    private String resolveRootId(String parentId) {
        if (parentId == null || parentId.trim().isEmpty()) {
            return null;
        }
        CommentDocument parent = commentRepository.findById(parentId)
                .orElseThrow(() -> new BusinessException("parent comment not found"));
        return parent.getRootId() == null ? parent.getId() : parent.getRootId();
    }

    private Instant parseCursor(String cursor) {
        try {
            return Instant.parse(cursor);
        } catch (DateTimeParseException exception) {
            throw new BusinessException("cursor must be ISO-8601 time, for example 2026-05-14T08:00:00Z");
        }
    }

    private CommentResponse toResponse(CommentDocument comment) {
        CommentResponse response = new CommentResponse();
        response.setId(comment.getId());
        response.setContentId(comment.getContentId());
        response.setUserId(comment.getUserId());
        response.setParentId(comment.getParentId());
        response.setRootId(comment.getRootId());
        response.setBody(comment.getBody());
        response.setLikeCount(comment.getLikeCount());
        response.setCreatedAt(comment.getCreatedAt());
        return response;
    }
}

