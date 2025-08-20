package com.inshots.news.feed.dto;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)

public class NewsResponseDto<T> {
    Integer totalCount;
    String query;
    String endpoint;
    T metadata;
    List<NewsArticleResponseDto> articles;
}
