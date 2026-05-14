package com.bigtech.contentplatform.interaction.repository;

import com.bigtech.contentplatform.interaction.document.CommentDocument;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.Instant;

public interface CommentRepository extends MongoRepository<CommentDocument, String> {
    Slice<CommentDocument> findByContentIdAndDeletedFalseOrderByCreatedAtDesc(Long contentId, Pageable pageable);

    Slice<CommentDocument> findByContentIdAndDeletedFalseAndCreatedAtLessThanOrderByCreatedAtDesc(
            Long contentId,
            Instant cursor,
            Pageable pageable
    );
}

