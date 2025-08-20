package com.inshots.news.feed.service;

import com.inshots.news.feed.dto.NewsArticleResponseDto;

public interface SummaryGenerator {
    <T extends NewsArticleResponseDto> T enrichWithLLMSummary(T newsArticleDto);
}
