package com.inshots.news.feed.service;

import com.inshots.news.feed.dto.NewsResponseDto;
import com.inshots.news.feed.dto.ScoreResponseDto;

public interface ScoreNewsService {
    NewsResponseDto<ScoreResponseDto> getArticlesByScore(Double minScore, Integer limit);

    // Additional method for getting score distribution statistics
    ScoreResponseDto getScoreStatistics();
}
