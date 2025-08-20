package com.inshots.news.feed.service;

import com.inshots.news.feed.dto.NewsResponseDto;

public interface CategoryNewsService {
    NewsResponseDto<Object> getArticlesByCategory(String categoryName, Integer limit);
}
