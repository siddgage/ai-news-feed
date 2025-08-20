package com.inshots.news.feed.service;

import com.inshots.news.feed.dto.NearbyResponseDto;
import com.inshots.news.feed.dto.NewsResponseDto;

public interface NearbyNewsService {
    NewsResponseDto<NearbyResponseDto> getArticlesNearby(Double latitude, Double longitude,
                                                         Double radiusKm, Integer limit);
}
