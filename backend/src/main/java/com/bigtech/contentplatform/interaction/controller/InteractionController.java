package com.bigtech.contentplatform.interaction.controller;

import com.bigtech.contentplatform.common.ApiResponse;
import com.bigtech.contentplatform.common.PageResponse;
import com.bigtech.contentplatform.interaction.dto.CommentCreateRequest;
import com.bigtech.contentplatform.interaction.dto.CommentResponse;
import com.bigtech.contentplatform.interaction.dto.InteractionStatsResponse;
import com.bigtech.contentplatform.interaction.entity.InteractionType;
import com.bigtech.contentplatform.interaction.service.CommentService;
import com.bigtech.contentplatform.interaction.service.InteractionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/contents/{contentId}")
public class InteractionController {
    private final InteractionService interactionService;
    private final CommentService commentService;

    public InteractionController(InteractionService interactionService, CommentService commentService) {
        this.interactionService = interactionService;
        this.commentService = commentService;
    }

    @PostMapping("/likes")
    public ApiResponse<InteractionStatsResponse> toggleLike(@PathVariable Long contentId, @RequestParam Long userId) {
        return ApiResponse.ok(interactionService.toggle(contentId, userId, InteractionType.LIKE));
    }

    @PostMapping("/favorites")
    public ApiResponse<InteractionStatsResponse> toggleFavorite(@PathVariable Long contentId, @RequestParam Long userId) {
        return ApiResponse.ok(interactionService.toggle(contentId, userId, InteractionType.FAVORITE));
    }

    @GetMapping("/stats")
    public ApiResponse<InteractionStatsResponse> stats(@PathVariable Long contentId,
                                                       @RequestParam(required = false) Long userId) {
        return ApiResponse.ok(interactionService.getStats(contentId, userId));
    }

    @PostMapping("/comments")
    public ApiResponse<CommentResponse> comment(@PathVariable Long contentId,
                                                @Valid @RequestBody CommentCreateRequest request) {
        return ApiResponse.ok(commentService.create(contentId, request));
    }

    @GetMapping("/comments")
    public ApiResponse<PageResponse<CommentResponse>> comments(@PathVariable Long contentId,
                                                               @RequestParam(required = false) String cursor,
                                                               @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(commentService.list(contentId, cursor, size));
    }
}

