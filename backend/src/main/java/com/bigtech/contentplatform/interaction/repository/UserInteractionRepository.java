package com.bigtech.contentplatform.interaction.repository;

import com.bigtech.contentplatform.interaction.entity.InteractionType;
import com.bigtech.contentplatform.interaction.entity.UserInteractionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserInteractionRepository extends JpaRepository<UserInteractionEntity, Long> {
    Optional<UserInteractionEntity> findByContentIdAndUserIdAndType(Long contentId, Long userId, InteractionType type);
}

