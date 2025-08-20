package com.inshots.news.feed.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SourceResponseDto {
    String requestedSource;
    List<String> matchedSource;
    Integer totalArticlesFromSource;
    String searchType;
    String oldestArticleDate;
    String newestArticleDate;
    Double avgRelevanceScore;
}
