package com.inshots.news.feed.service;

import com.inshots.news.feed.dto.NewsResponseDto;
import com.inshots.news.feed.dto.SourceResponseDto;

import java.util.List;

public interface SourceNewsService {

    NewsResponseDto<SourceResponseDto> getArticlesBySource(String sourceName, Integer limit, Boolean exactMatch);

    List<String> getAllAvailableSources();

    List<Object[]> getSourceStatistics();
}
