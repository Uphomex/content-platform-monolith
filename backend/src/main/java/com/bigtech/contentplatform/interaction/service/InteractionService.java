package com.bigtech.contentplatform.interaction.service;

import com.bigtech.contentplatform.common.BusinessException;
import com.bigtech.contentplatform.content.repository.ContentRepository;
import com.bigtech.contentplatform.event.PlatformEventPublisher;
import com.bigtech.contentplatform.interaction.dto.InteractionStatsResponse;
import com.bigtech.contentplatform.interaction.entity.InteractionStatsEntity;
import com.bigtech.contentplatform.interaction.entity.InteractionType;
import com.bigtech.contentplatform.interaction.entity.UserInteractionEntity;
import com.bigtech.contentplatform.interaction.repository.InteractionStatsRepository;
import com.bigtech.contentplatform.interaction.repository.UserInteractionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class InteractionService {
    private final ContentRepository contentRepository;
    private final InteractionStatsRepository statsRepository;
    private final UserInteractionRepository userInteractionRepository;
    private final PlatformEventPublisher eventPublisher;

    public InteractionService(ContentRepository contentRepository,
                              InteractionStatsRepository statsRepository,
                              UserInteractionRepository userInteractionRepository,
                              PlatformEventPublisher eventPublisher) {
        this.contentRepository = contentRepository;
        this.statsRepository = statsRepository;
        this.userInteractionRepository = userInteractionRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public InteractionStatsResponse toggle(Long contentId, Long userId, InteractionType type) {
        ensureContentExists(contentId);
        InteractionStatsEntity stats = lockOrCreate(contentId);
        Optional<UserInteractionEntity> existed = userInteractionRepository.findByContentIdAndUserIdAndType(contentId, userId, type);
        boolean active;
        if (existed.isPresent()) {
            userInteractionRepository.delete(existed.get());
            increment(stats, type, -1);
            active = false;
        } else {
            UserInteractionEntity entity = new UserInteractionEntity();
            entity.setContentId(contentId);
            entity.setUserId(userId);
            entity.setType(type);
            userInteractionRepository.save(entity);
            increment(stats, type, 1);
            active = true;
        }
        statsRepository.save(stats);
        eventPublisher.publishInteractionChanged(contentId, userId, type.name(), active);
        return toResponse(stats, userId);
    }

    @Transactional(readOnly = true)
    public InteractionStatsResponse getStats(Long contentId, Long userId) {
        InteractionStatsEntity stats = statsRepository.findById(contentId).orElse(newStats(contentId));
        return toResponse(stats, userId);
    }

    @Transactional(readOnly = true)
    public Map<Long, InteractionStatsResponse> batchStats(Collection<Long> contentIds) {
        Map<Long, InteractionStatsResponse> result = new HashMap<Long, InteractionStatsResponse>();
        for (InteractionStatsEntity stats : statsRepository.findByContentIdIn(contentIds)) {
            result.put(stats.getContentId(), toResponse(stats, null));
        }
        for (Long contentId : contentIds) {
            if (!result.containsKey(contentId)) {
                result.put(contentId, toResponse(newStats(contentId), null));
            }
        }
        return result;
    }

    @Transactional
    public void increaseCommentCount(Long contentId) {
        InteractionStatsEntity stats = lockOrCreate(contentId);
        stats.setCommentCount(stats.getCommentCount() + 1);
        statsRepository.save(stats);
        eventPublisher.publishInteractionChanged(contentId, null, "COMMENT", true);
    }

    private void ensureContentExists(Long contentId) {
        contentRepository.findByIdAndDeletedAtIsNull(contentId)
                .orElseThrow(() -> new BusinessException("content not found"));
    }

    private InteractionStatsEntity lockOrCreate(Long contentId) {
        return statsRepository.lockByContentId(contentId).orElseGet(() -> {
            InteractionStatsEntity stats = newStats(contentId);
            return statsRepository.saveAndFlush(stats);
        });
    }

    private InteractionStatsEntity newStats(Long contentId) {
        InteractionStatsEntity stats = new InteractionStatsEntity();
        stats.setContentId(contentId);
        stats.setLikeCount(0);
        stats.setFavoriteCount(0);
        stats.setCommentCount(0);
        return stats;
    }

    private void increment(InteractionStatsEntity stats, InteractionType type, int delta) {
        if (type == InteractionType.LIKE) {
            stats.setLikeCount(Math.max(0, stats.getLikeCount() + delta));
        }
        if (type == InteractionType.FAVORITE) {
            stats.setFavoriteCount(Math.max(0, stats.getFavoriteCount() + delta));
        }
    }

    private InteractionStatsResponse toResponse(InteractionStatsEntity stats, Long userId) {
        InteractionStatsResponse response = new InteractionStatsResponse();
        response.setContentId(stats.getContentId());
        response.setLikeCount(stats.getLikeCount());
        response.setFavoriteCount(stats.getFavoriteCount());
        response.setCommentCount(stats.getCommentCount());
        if (userId != null) {
            response.setLikedByMe(userInteractionRepository.findByContentIdAndUserIdAndType(
                    stats.getContentId(), userId, InteractionType.LIKE).isPresent());
            response.setFavoritedByMe(userInteractionRepository.findByContentIdAndUserIdAndType(
                    stats.getContentId(), userId, InteractionType.FAVORITE).isPresent());
        }
        return response;
    }
}

