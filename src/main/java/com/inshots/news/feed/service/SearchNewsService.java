package com.inshots.news.feed.service;

import com.inshots.news.feed.dto.NewsResponseDto;
import com.inshots.news.feed.dto.SearchResponseDto;

public interface SearchNewsService {

    NewsResponseDto<SearchResponseDto> searchArticles(String searchQuery, Integer limit);

}
