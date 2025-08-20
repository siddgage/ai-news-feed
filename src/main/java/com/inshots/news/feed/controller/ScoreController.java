package com.inshots.news.feed.controller;


import com.inshots.news.feed.dto.NewsResponseDto;
import com.inshots.news.feed.dto.ScoreResponseDto;
import com.inshots.news.feed.service.ScoreNewsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static com.inshots.news.common.constants.UrlConstants.*;

@RestController
@RequestMapping(NEWS_SERVICE + API + V1 + NEWS)
@RequiredArgsConstructor
@Slf4j
@Validated
@Tag(name = "News Articles", description = "APIs for retrieving news articles")
public class ScoreController {

    private final ScoreNewsService scoreNewsService;

    @GetMapping("/score")
    @Operation(
            summary = "Get articles by minimum relevance score",
            description = "Retrieve news articles with relevance score above the specified threshold, ordered by score (highest first)"
    )
    @ApiResponse(responseCode = "200", description = "Articles retrieved successfully")
    @ApiResponse(responseCode = "400", description = "Invalid score parameter")
    public ResponseEntity<NewsResponseDto<ScoreResponseDto>> getArticlesByScore(
            @Parameter(description = "Minimum relevance score (0.0 to 1.0)", example = "0.7")
            @RequestParam
            @DecimalMin(value = "0.0", message = "Score must be between 0.0 and 1.0")
            @DecimalMax(value = "1.0", message = "Score must be between 0.0 and 1.0")
            Double minScore,

            @Parameter(description = "Maximum number of articles to return (default: 5)", example = "5")
            @RequestParam(defaultValue = "5")
            @Min(value = 1, message = "Limit must be at least 1")
            Integer limit) {

        log.info("Request received for minimum score: {} with limit: {}", minScore, limit);
        return ResponseEntity.ok(scoreNewsService.getArticlesByScore(minScore, limit));
    }

    @GetMapping("/score/statistics")
    @Operation(
            summary = "Get score distribution statistics",
            description = "Get statistical information about relevance scores in the database"
    )
    @ApiResponse(responseCode = "200", description = "Statistics retrieved successfully")
    public ResponseEntity<ScoreResponseDto> getScoreStatistics() {
        return ResponseEntity.ok(scoreNewsService.getScoreStatistics());
    }
}
