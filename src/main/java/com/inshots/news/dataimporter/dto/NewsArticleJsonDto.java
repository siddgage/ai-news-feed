package com.inshots.news.dataimporter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class NewsArticleJsonDto {
    String id;
    String title;
    String description;
    String url;
    @JsonProperty("publication_date")
    LocalDateTime publicationDate;
    @JsonProperty("source_name")
    String sourceName;
    List<String> category;
    @JsonProperty("relevance_score")
    Double relevanceScore;
    Double latitude;
    Double longitude;
}
