package com.inshots.news.feed.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;


@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class NewsArticleWithDistanceDto extends NewsArticleResponseDto {
    Double distanceKm;
    String distanceDescription;
}
