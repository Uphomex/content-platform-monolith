package com.bigtech.contentplatform.content.repository;

import com.bigtech.contentplatform.content.document.ContentSearchDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface ContentSearchRepository extends ElasticsearchRepository<ContentSearchDocument, String> {
}

