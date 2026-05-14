package com.bigtech.contentplatform.interaction.repository;

import com.bigtech.contentplatform.interaction.entity.InteractionStatsEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import javax.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface InteractionStatsRepository extends JpaRepository<InteractionStatsEntity, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select stats from InteractionStatsEntity stats where stats.contentId = :contentId")
    Optional<InteractionStatsEntity> lockByContentId(@Param("contentId") Long contentId);

    List<InteractionStatsEntity> findByContentIdIn(Collection<Long> contentIds);
}

