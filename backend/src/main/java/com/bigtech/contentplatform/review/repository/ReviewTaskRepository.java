package com.bigtech.contentplatform.review.repository;

import com.bigtech.contentplatform.review.entity.ReviewTaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReviewTaskRepository extends JpaRepository<ReviewTaskEntity, Long> {
    Optional<ReviewTaskEntity> findByRequestId(String requestId);

    List<ReviewTaskEntity> findTop5ByContentIdOrderByCreatedAtDesc(Long contentId);
}
