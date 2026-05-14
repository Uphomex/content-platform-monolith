package com.bigtech.contentplatform.content.repository;

import com.bigtech.contentplatform.content.document.ContentBodyDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface ContentBodyRepository extends MongoRepository<ContentBodyDocument, String> {
    Optional<ContentBodyDocument> findByContentId(Long contentId);
}

