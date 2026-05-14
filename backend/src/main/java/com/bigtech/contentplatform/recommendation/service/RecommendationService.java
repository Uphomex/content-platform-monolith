package com.bigtech.contentplatform.recommendation.service;

import com.bigtech.contentplatform.common.PageResponse;
import com.bigtech.contentplatform.content.dto.ContentListItemResponse;
import com.bigtech.contentplatform.content.entity.ContentStatus;
import com.bigtech.contentplatform.content.service.ContentQueryService;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class RecommendationService {
    private final ContentQueryService contentQueryService;

    public RecommendationService(ContentQueryService contentQueryService) {
        this.contentQueryService = contentQueryService;
    }

    public List<ContentListItemResponse> feed(int size) {
        PageResponse<ContentListItemResponse> latest = contentQueryService.list(
                null, ContentStatus.APPROVED, null, 0, Math.max(size * 4, 40));
        List<ContentListItemResponse> candidates = new ArrayList<ContentListItemResponse>(latest.getItems());
        candidates.sort(Comparator.comparingDouble(this::score).reversed());
        return candidates.subList(0, Math.min(size, candidates.size()));
    }

    private double score(ContentListItemResponse item) {
        double interactionScore = 0;
        if (item.getStats() != null) {
            interactionScore = item.getStats().getLikeCount() * 3
                    + item.getStats().getFavoriteCount() * 5
                    + item.getStats().getCommentCount() * 2;
        }
        double recencyScore = 0;
        if (item.getPublishedAt() != null) {
            long hours = Math.max(1, Duration.between(item.getPublishedAt(), Instant.now()).toHours());
            recencyScore = 72.0 / hours;
        }
        return interactionScore + recencyScore;
    }
}

