package com.inshots.news.feed.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SearchResponseDto {
    String originalQuery;
    String[] processedKeywords;
    Integer totalMatches;
    String searchType;
    Long searchTimeMs;
    Double avgRelevanceScore;
    Integer keywordCount;
    Boolean hasSpecialCharacters;
    String searchStrategy;
}
