package com.inshots.news.feed.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class NearbyResponseDto {
    Double searchLatitude;
    Double searchLongitude;
    Double searchRadiusKm;
    Integer totalFound;
    Double closestDistanceKm;
    Double furthestDistanceKm;
    Double averageDistanceKm;
}
