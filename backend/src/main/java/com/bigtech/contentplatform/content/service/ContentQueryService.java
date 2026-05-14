package com.bigtech.contentplatform.content.service;

import com.bigtech.contentplatform.common.BusinessException;
import com.bigtech.contentplatform.common.PageResponse;
import com.bigtech.contentplatform.content.document.ContentBodyDocument;
import com.bigtech.contentplatform.content.document.ContentSearchDocument;
import com.bigtech.contentplatform.content.dto.ContentDetailResponse;
import com.bigtech.contentplatform.content.dto.ContentListItemResponse;
import com.bigtech.contentplatform.content.entity.ContentEntity;
import com.bigtech.contentplatform.content.entity.ContentStatus;
import com.bigtech.contentplatform.content.repository.ContentBodyRepository;
import com.bigtech.contentplatform.content.repository.ContentRepository;
import com.bigtech.contentplatform.interaction.dto.InteractionStatsResponse;
import com.bigtech.contentplatform.interaction.service.InteractionService;
import org.elasticsearch.index.query.QueryBuilders;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ContentQueryService {
    private static final Logger log = LoggerFactory.getLogger(ContentQueryService.class);

    private final ContentRepository contentRepository;
    private final ContentBodyRepository bodyRepository;
    private final ContentMapper contentMapper;
    private final InteractionService interactionService;
    private final ElasticsearchOperations elasticsearchOperations;

    public ContentQueryService(ContentRepository contentRepository,
                               ContentBodyRepository bodyRepository,
                               ContentMapper contentMapper,
                               InteractionService interactionService,
                               ElasticsearchOperations elasticsearchOperations) {
        this.contentRepository = contentRepository;
        this.bodyRepository = bodyRepository;
        this.contentMapper = contentMapper;
        this.interactionService = interactionService;
        this.elasticsearchOperations = elasticsearchOperations;
    }

    @Transactional(readOnly = true)
    public ContentDetailResponse detail(Long contentId) {
        ContentEntity content = contentRepository.findByIdAndDeletedAtIsNull(contentId)
                .orElseThrow(() -> new BusinessException("content not found"));
        return contentMapper.toDetail(content);
    }

    @Transactional(readOnly = true)
    public PageResponse<ContentListItemResponse> list(String keyword,
                                                      ContentStatus status,
                                                      Long authorId,
                                                      int page,
                                                      int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 50);
        ContentStatus queryStatus = status == null ? ContentStatus.APPROVED : status;
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "publishedAt", "updatedAt"));

        if (hasText(keyword) && authorId == null && queryStatus == ContentStatus.APPROVED) {
            PageResponse<ContentListItemResponse> esResult = searchByElasticsearch(keyword, pageable);
            if (esResult != null) {
                return esResult;
            }
        }

        Page<ContentEntity> contentPage;
        if (authorId != null) {
            contentPage = contentRepository.findByAuthorIdAndDeletedAtIsNull(authorId, pageable);
        } else {
            contentPage = contentRepository.findByStatusAndDeletedAtIsNull(queryStatus, pageable);
        }
        List<ContentListItemResponse> items = mapEntities(contentPage.getContent());
        return PageResponse.of(items, contentPage.getTotalElements(), safePage, safeSize);
    }

    public List<ContentListItemResponse> mapEntities(List<ContentEntity> contents) {
        List<Long> contentIds = contents.stream().map(ContentEntity::getId).collect(Collectors.toList());
        Map<Long, ContentBodyDocument> bodyMap = new HashMap<Long, ContentBodyDocument>();
        for (ContentBodyDocument body : bodyRepository.findAllById(contentIds.stream()
                .map(String::valueOf)
                .collect(Collectors.toList()))) {
            bodyMap.put(body.getContentId(), body);
        }
        Map<Long, InteractionStatsResponse> statsMap = interactionService.batchStats(contentIds);
        List<ContentListItemResponse> result = new ArrayList<ContentListItemResponse>();
        for (ContentEntity content : contents) {
            ContentBodyDocument body = bodyMap.get(content.getId());
            result.add(toListItem(content, body, statsMap.get(content.getId())));
        }
        return result;
    }

    private PageResponse<ContentListItemResponse> searchByElasticsearch(String keyword, Pageable pageable) {
        try {
            NativeSearchQuery query = new NativeSearchQueryBuilder()
                    .withQuery(QueryBuilders.multiMatchQuery(keyword, "title", "summary", "body", "tags"))
                    .withPageable(pageable)
                    .build();
            SearchHits<ContentSearchDocument> hits = elasticsearchOperations.search(query, ContentSearchDocument.class);
            List<ContentListItemResponse> items = new ArrayList<ContentListItemResponse>();
            for (SearchHit<ContentSearchDocument> hit : hits) {
                items.add(toListItem(hit.getContent()));
            }
            return PageResponse.of(items, hits.getTotalHits(), pageable.getPageNumber(), pageable.getPageSize());
        } catch (RuntimeException exception) {
            log.warn("Elasticsearch search failed, fallback to MySQL list. keyword={}", keyword, exception);
            return null;
        }
    }

    private ContentListItemResponse toListItem(ContentEntity content,
                                               ContentBodyDocument body,
                                               InteractionStatsResponse stats) {
        ContentListItemResponse response = new ContentListItemResponse();
        response.setId(content.getId());
        response.setAuthorId(content.getAuthorId());
        response.setTitle(content.getTitle());
        response.setSummary(content.getSummary());
        response.setCoverUrl(content.getCoverUrl());
        response.setStatus(content.getStatus());
        response.setPublishedAt(content.getPublishedAt());
        response.setTags(body == null ? null : body.getTags());
        response.setStats(stats);
        return response;
    }

    private ContentListItemResponse toListItem(ContentSearchDocument document) {
        ContentListItemResponse response = new ContentListItemResponse();
        response.setId(document.getContentId());
        response.setAuthorId(document.getAuthorId());
        response.setTitle(document.getTitle());
        response.setSummary(document.getSummary());
        response.setTags(document.getTags());
        response.setStatus(document.getStatus());
        response.setPublishedAt(document.getPublishedAt());
        InteractionStatsResponse stats = new InteractionStatsResponse();
        stats.setContentId(document.getContentId());
        stats.setLikeCount(document.getLikeCount() == null ? 0 : document.getLikeCount());
        stats.setFavoriteCount(document.getFavoriteCount() == null ? 0 : document.getFavoriteCount());
        stats.setCommentCount(document.getCommentCount() == null ? 0 : document.getCommentCount());
        response.setStats(stats);
        return response;
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}

