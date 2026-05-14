package com.bigtech.contentplatform.recommendation.controller;

import com.bigtech.contentplatform.common.ApiResponse;
import com.bigtech.contentplatform.content.dto.ContentListItemResponse;
import com.bigtech.contentplatform.recommendation.service.RecommendationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {
    private final RecommendationService recommendationService;

    public RecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @GetMapping("/feed")
    public ApiResponse<List<ContentListItemResponse>> feed(@RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(recommendationService.feed(Math.min(Math.max(size, 1), 50)));
    }
}

