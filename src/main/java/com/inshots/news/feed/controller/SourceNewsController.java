package com.inshots.news.feed.controller;

import com.inshots.news.feed.dto.NewsResponseDto;
import com.inshots.news.feed.dto.SourceResponseDto;
import com.inshots.news.feed.service.SourceNewsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static com.inshots.news.common.constants.UrlConstants.*;
import static com.inshots.news.common.constants.UrlConstants.NEWS;

@RestController
@RequestMapping(NEWS_SERVICE + API + V1 + NEWS)
@RequiredArgsConstructor
@Slf4j
@Validated
@Tag(name = "News Articles", description = "APIs for retrieving news articles")
public class SourceNewsController {

    private final SourceNewsService sourceNewsService;

    @GetMapping("/source")
    @Operation(
            summary = "Get articles by source name",
            description = "Retrieve news articles from a specific source, ordered by publication date (most recent first)"
    )
    @ApiResponse(responseCode = "200", description = "Articles retrieved successfully")
    @ApiResponse(responseCode = "404", description = "Source not found")
    @ApiResponse(responseCode = "400", description = "Invalid source parameters")
    public ResponseEntity<NewsResponseDto<SourceResponseDto>> getArticlesBySource(
            @Parameter(description = "Source name", example = "Reuters")
            @RequestParam
            @NotBlank(message = "Source name cannot be blank")
            @Size(min = 2, max = 200, message = "Source name must be between 2 and 200 characters")
            String source,

            @Parameter(description = "Maximum number of articles to return (default: 5)", example = "10")
            @RequestParam(defaultValue = "5")
            @Min(value = 1, message = "Limit must be at least 1")
            Integer limit,

            @Parameter(description = "Exact match for source name (default: true)", example = "true")
            @RequestParam(defaultValue = "true")
            Boolean exactMatch) {

        log.info("Request received for source: '{}', limit: {}, exactMatch: {}", source, limit, exactMatch);
        return ResponseEntity.ok(sourceNewsService.getArticlesBySource(source, limit, exactMatch));
    }

    @GetMapping("/sources")
    @Operation(
            summary = "Get all available sources",
            description = "Retrieve list of all news sources available in the database"
    )
    @ApiResponse(responseCode = "200", description = "Sources retrieved successfully")
    public ResponseEntity<List<String>> getAllSources() {
        return ResponseEntity.ok(sourceNewsService.getAllAvailableSources());
    }

    @GetMapping("/sources/statistics")
    @Operation(
            summary = "Get source statistics",
            description = "Get article count statistics for each news source"
    )
    @ApiResponse(responseCode = "200", description = "Statistics retrieved successfully")
    public ResponseEntity<List<Object[]>> getSourceStatistics() {
        return ResponseEntity.ok(sourceNewsService.getSourceStatistics());
    }
}
