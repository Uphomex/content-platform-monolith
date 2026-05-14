package com.bigtech.contentplatform.content.repository;

import com.bigtech.contentplatform.content.entity.ContentEntity;
import com.bigtech.contentplatform.content.entity.ContentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ContentRepository extends JpaRepository<ContentEntity, Long> {
    Optional<ContentEntity> findByIdAndDeletedAtIsNull(Long id);

    Page<ContentEntity> findByStatusAndDeletedAtIsNull(ContentStatus status, Pageable pageable);

    Page<ContentEntity> findByAuthorIdAndDeletedAtIsNull(Long authorId, Pageable pageable);

    List<ContentEntity> findTop80ByStatusAndDeletedAtIsNullOrderByPublishedAtDesc(ContentStatus status);
}

