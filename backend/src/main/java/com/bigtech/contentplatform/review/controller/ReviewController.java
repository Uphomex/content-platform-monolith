package com.bigtech.contentplatform.review.controller;

import com.bigtech.contentplatform.common.ApiResponse;
import com.bigtech.contentplatform.config.AppProperties;
import com.bigtech.contentplatform.content.dto.ContentDetailResponse;
import com.bigtech.contentplatform.content.service.ContentMapper;
import com.bigtech.contentplatform.review.dto.ReviewCallbackRequest;
import com.bigtech.contentplatform.review.dto.ReviewTaskResponse;
import com.bigtech.contentplatform.review.service.ReviewService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {
    private final ReviewService reviewService;
    private final ContentMapper contentMapper;
    private final AppProperties appProperties;

    public ReviewController(ReviewService reviewService, ContentMapper contentMapper, AppProperties appProperties) {
        this.reviewService = reviewService;
        this.contentMapper = contentMapper;
        this.appProperties = appProperties;
    }

    @PostMapping("/callbacks")
    public ApiResponse<ContentDetailResponse> callback(@RequestHeader(value = "X-Callback-Secret", required = false) String secret,
                                                       @Valid @RequestBody ReviewCallbackRequest request) {
        String expectedSecret = appProperties.getAiReview().getCallbackSecret();
        if (expectedSecret != null && !expectedSecret.equals(secret)) {
            return ApiResponse.fail("invalid callback secret");
        }
        return ApiResponse.ok(contentMapper.toDetail(reviewService.handleCallback(request)));
    }

    @GetMapping("/tasks")
    public ApiResponse<List<ReviewTaskResponse>> tasks(@RequestParam Long contentId) {
        return ApiResponse.ok(reviewService.latestTasks(contentId));
    }
}
