package com.inshots.news.feed.controller;

import com.inshots.news.feed.dto.NearbyResponseDto;
import com.inshots.news.feed.dto.NewsResponseDto;
import com.inshots.news.feed.service.NearbyNewsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import static com.inshots.news.common.constants.UrlConstants.*;

@RestController
@RequestMapping(NEWS_SERVICE + API + V1 + NEWS)
@RequiredArgsConstructor
@Slf4j
@Validated
@Tag(name = "News Articles", description = "APIs for retrieving news articles")
public class NearbyNewsController {

    private final NearbyNewsService nearbyNewsService;

    @GetMapping("/nearby")
    @Operation(
            summary = "Get articles near location",
            description = "Retrieve news articles within a specified radius of a geographic location, ranked by distance (closest first)"
    )
    @ApiResponse(responseCode = "200", description = "Articles retrieved successfully")
    @ApiResponse(responseCode = "400", description = "Invalid location parameters")
    public ResponseEntity<NewsResponseDto<NearbyResponseDto>> getNearbyArticles(
            @Parameter(description = "Latitude coordinate (-90 to 90)", example = "37.7749", required = true)
            @RequestParam
            @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90")
            @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90")
            Double latitude,

            @Parameter(description = "Longitude coordinate (-180 to 180)", example = "-122.4194", required = true)
            @RequestParam
            @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180")
            @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180")
            Double longitude,

            @Parameter(description = "Search radius in kilometers (default: 10)", example = "25")
            @RequestParam(defaultValue = "10")
            @DecimalMin(value = "0.1", message = "Radius must be at least 0.1 km")
            @DecimalMax(value = "1000.0", message = "Radius cannot exceed 1000 km")
            Double radiusKm,

            @Parameter(description = "Maximum number of articles to return (default: 5)", example = "10")
            @RequestParam(defaultValue = "5")
            @Min(value = 1, message = "Limit must be at least 1")
            @Max(value = 100, message = "Limit cannot exceed 100")
            Integer limit) {

        log.info("Nearby search request - lat: {}, lon: {}, radius: {}km, limit: {}",
                latitude, longitude, radiusKm, limit);
        return ResponseEntity.ok(nearbyNewsService.getArticlesNearby(latitude, longitude, radiusKm, limit));
    }
}
