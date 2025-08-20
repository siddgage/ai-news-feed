package com.inshots.news.feed.service.impl;

import com.inshots.news.feed.dto.NearbyResponseDto;
import com.inshots.news.feed.dto.NewsArticleWithDistanceDto;
import com.inshots.news.feed.dto.NewsResponseDto;
import com.inshots.news.feed.entity.NewsArticle;
import com.inshots.news.feed.repository.NewsArticleRepository;
import com.inshots.news.feed.service.NearbyNewsService;
import com.inshots.news.feed.service.SummaryGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class NearbyNewsServiceImpl implements NearbyNewsService {

    private final NewsArticleRepository newsArticleRepository;
    private final SummaryGenerator grogSummaryGenerator;

    @Override
    public NewsResponseDto<NearbyResponseDto> getArticlesNearby(Double latitude, Double longitude,
                                                                Double radiusKm, Integer limit) {
        log.info("Searching articles near lat: {}, lon: {}, radius: {}km, limit: {}",
                latitude, longitude, radiusKm, limit);

        validateCoordinates(latitude, longitude, radiusKm);
        double searchRadius = (radiusKm != null && radiusKm > 0) ? radiusKm : 10.0;

        List<Object[]> results = newsArticleRepository.findArticlesNearLocationWithDistance(latitude, longitude, radiusKm, limit);

        if (results.isEmpty()) {
            log.warn("No articles found near lat: {}, lon: {} within {}km radius", latitude, longitude, searchRadius);
        }

        List<NewsArticleWithDistanceDto> articleDTOs = results.stream()
                .map(this::convertToDTO)
                .map(grogSummaryGenerator::enrichWithLLMSummary)
                .collect(Collectors.toList());

        NearbyResponseDto metadata = calculateNearbyMetadata(
                articleDTOs, latitude, longitude, searchRadius);

        return NewsResponseDto.<NearbyResponseDto>builder()
                .articles(List.copyOf(articleDTOs))
                .totalCount(articleDTOs.size())
                .query(String.format("lat: %.6f, lon: %.6f, radius: %.1fkm", latitude, longitude, searchRadius))
                .endpoint("nearby")
                .metadata(metadata)
                .build();
    }

    private void validateCoordinates(Double latitude, Double longitude, Double radiusKm) {
        if (latitude == null || longitude == null) {
            throw new IllegalArgumentException("Latitude and longitude are required");
        }
        if (latitude < -90.0 || latitude > 90.0) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90 degrees");
        }
        if (longitude < -180.0 || longitude > 180.0) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180 degrees");
        }
        if (radiusKm != null && (radiusKm <= 0 || radiusKm > 1000)) {
            throw new IllegalArgumentException("Radius must be between 0.1 and 1000 km");
        }
    }

    private List<Object[]> searchArticlesByMode(Double latitude, Double longitude,
                                                Double radiusKm, Integer limit) {
        return newsArticleRepository.findArticlesNearLocationWithDistance(latitude, longitude, radiusKm, limit);

    }

    private List<Object[]> searchWithBoundingBox(Double latitude, Double longitude,
                                                 Double radiusKm, Integer limit) {
        // Calculate bounding box coordinates
        double latDelta = radiusKm / 111.0; // Approximately 111 km per degree latitude
        double lonDelta = radiusKm / (111.0 * Math.cos(Math.toRadians(latitude)));

        List<NewsArticle> articles = newsArticleRepository.findArticlesInBoundingBox(
                latitude - latDelta, latitude + latDelta,
                longitude - lonDelta, longitude + lonDelta);

        // Convert to Object[] format and calculate distances
        return articles.stream()
                .limit(limit)
                .map(article -> {
                    double distance = calculateHaversineDistance(latitude, longitude,
                            article.getLatitude(), article.getLongitude());
                    return new Object[]{article, distance};
                })
                .sorted((o1, o2) -> Double.compare((Double) o1[1], (Double) o2[1]))
                .toList();
    }

    private NewsArticleWithDistanceDto convertToDTO(Object[] result) {
        NewsArticle article = extractArticleFromResult(result);
        Double distanceKm = extractDistanceFromResult(result);

        String primaryCategory = article.getArticleCategories().stream()
                .findFirst()
                .map(ac -> ac.getCategory().getName())
                .orElse("Uncategorized");

        return NewsArticleWithDistanceDto.builder()
                .title(article.getTitle())
                .description(article.getDescription())
                .url(article.getUrl())
                .publicationDate(article.getPublicationDate())
                .sourceName(article.getSourceName())
                .category(primaryCategory)
                .relevanceScore(article.getRelevanceScore())
                .llmSummary(article.getLlmSummary())
                .latitude(article.getLatitude())
                .longitude(article.getLongitude())
                .distanceDescription(formatDistance(distanceKm))
                .distanceKm(roundToTwoDecimals(distanceKm))
                .build();
    }

    private NewsArticle extractArticleFromResult(Object[] result) {
        String articleId = (String) result[0];
        return newsArticleRepository.findById(articleId).orElse(null);
    }

    private Double extractDistanceFromResult(Object[] result) {
        return ((BigDecimal) result[result.length - 1]).doubleValue();
    }

    private NearbyResponseDto calculateNearbyMetadata(List<NewsArticleWithDistanceDto> articles,
                                                      Double latitude, Double longitude,
                                                      Double radiusKm) {
        DoubleSummaryStatistics distanceStats = articles.stream()
                .mapToDouble(NewsArticleWithDistanceDto::getDistanceKm)
                .summaryStatistics();

        return NearbyResponseDto.builder()
                .searchLatitude(latitude)
                .searchLongitude(longitude)
                .searchRadiusKm(radiusKm)
                .totalFound(articles.size())
                .closestDistanceKm(articles.isEmpty() ? null : distanceStats.getMin())
                .furthestDistanceKm(articles.isEmpty() ? null : distanceStats.getMax())
                .averageDistanceKm(articles.isEmpty() ? null : distanceStats.getAverage())
                .build();
    }

    // Haversine distance calculation
    private double calculateHaversineDistance(double lat1, double lon1, double lat2, double lon2) {
        final int EARTH_RADIUS = 6371; // Earth's radius in kilometers

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS * c;
    }

    private String formatDistance(Double distanceKm) {
        if (distanceKm == null) return "Unknown distance";

        if (distanceKm < 1.0) {
            return String.format("%.0fm away", distanceKm * 1000);
        } else {
            return String.format("%.1fkm away", distanceKm);
        }
    }

    private Double roundToTwoDecimals(Double value) {
        if (value == null) return null;
        return BigDecimal.valueOf(value)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
