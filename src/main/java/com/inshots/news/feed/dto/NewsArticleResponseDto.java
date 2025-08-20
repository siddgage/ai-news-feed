package com.inshots.news.feed.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class NewsArticleResponseDto {
    String title;
    String description;
    String url;
    @JsonFormat(pattern = "dd-MM-yyyy hh:mm:ss", shape = JsonFormat.Shape.STRING)
    LocalDateTime publicationDate;
    String sourceName;
    String category;
    Double relevanceScore;
    String llmSummary;
    Double latitude;
    Double longitude;
}