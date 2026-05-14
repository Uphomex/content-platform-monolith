package com.bigtech.contentplatform.content.controller;

import com.bigtech.contentplatform.common.ApiResponse;
import com.bigtech.contentplatform.common.PageResponse;
import com.bigtech.contentplatform.content.dto.ContentDetailResponse;
import com.bigtech.contentplatform.content.dto.ContentListItemResponse;
import com.bigtech.contentplatform.content.dto.CreateContentRequest;
import com.bigtech.contentplatform.content.dto.UpdateContentRequest;
import com.bigtech.contentplatform.content.entity.ContentEntity;
import com.bigtech.contentplatform.content.entity.ContentStatus;
import com.bigtech.contentplatform.content.service.ContentCommandService;
import com.bigtech.contentplatform.content.service.ContentMapper;
import com.bigtech.contentplatform.content.service.ContentQueryService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/contents")
public class ContentController {
    private final ContentCommandService commandService;
    private final ContentQueryService queryService;
    private final ContentMapper contentMapper;

    public ContentController(ContentCommandService commandService,
                             ContentQueryService queryService,
                             ContentMapper contentMapper) {
        this.commandService = commandService;
        this.queryService = queryService;
        this.contentMapper = contentMapper;
    }

    @PostMapping
    public ApiResponse<ContentDetailResponse> create(@Valid @RequestBody CreateContentRequest request) {
        ContentEntity content = commandService.create(request);
        return ApiResponse.ok(contentMapper.toDetail(content));
    }

    @PutMapping("/{contentId}")
    public ApiResponse<ContentDetailResponse> update(@PathVariable Long contentId,
                                                     @Valid @RequestBody UpdateContentRequest request) {
        ContentEntity content = commandService.update(contentId, request);
        return ApiResponse.ok(contentMapper.toDetail(content));
    }

    @PostMapping("/{contentId}/submit-review")
    public ApiResponse<ContentDetailResponse> submitReview(@PathVariable Long contentId,
                                                           @RequestParam Long authorId) {
        ContentEntity content = commandService.submitForReview(contentId, authorId);
        return ApiResponse.ok(contentMapper.toDetail(content));
    }

    @DeleteMapping("/{contentId}")
    public ApiResponse<Void> delete(@PathVariable Long contentId, @RequestParam Long operatorId) {
        commandService.delete(contentId, operatorId);
        return ApiResponse.ok(null);
    }

    @GetMapping("/{contentId}")
    public ApiResponse<ContentDetailResponse> detail(@PathVariable Long contentId) {
        return ApiResponse.ok(queryService.detail(contentId));
    }

    @GetMapping
    public ApiResponse<PageResponse<ContentListItemResponse>> list(@RequestParam(required = false) String keyword,
                                                                   @RequestParam(required = false) ContentStatus status,
                                                                   @RequestParam(required = false) Long authorId,
                                                                   @RequestParam(defaultValue = "0") int page,
                                                                   @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(queryService.list(keyword, status, authorId, page, size));
    }
}

