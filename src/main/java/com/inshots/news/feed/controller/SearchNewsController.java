package com.inshots.news.feed.controller;

import com.inshots.news.feed.dto.NewsResponseDto;
import com.inshots.news.feed.dto.SearchResponseDto;
import com.inshots.news.feed.service.SearchNewsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static com.inshots.news.common.constants.UrlConstants.*;
import static com.inshots.news.common.constants.UrlConstants.NEWS;

@RestController
@RequestMapping(NEWS_SERVICE + API + V1 + NEWS)
@RequiredArgsConstructor
@Slf4j
@Validated
@Tag(name = "News Articles", description = "APIs for retrieving news articles")
public class SearchNewsController {

    private final SearchNewsService searchNewsService;

    @GetMapping("/search")
    @Operation(
            summary = "Get articles by search keywords",
            description = "Retrieve news articles with search keywords ordered by score (highest first) and publishing date desc"
    )
    @ApiResponse(responseCode = "200", description = "Articles retrieved successfully")
    @ApiResponse(responseCode = "400", description = "Invalid score parameter")
    public ResponseEntity<NewsResponseDto<SearchResponseDto>> getSearchResult(
            @Parameter(description = "String separated by space for multiple search query", example = "Finance Technology")
            @RequestParam
            @NotBlank(message = "Query cannot be blank")
            String query,

            @Parameter(description = "Maximum number of articles to return (default: 5)", example = "5")
            @RequestParam(defaultValue = "5")
            @Min(value = 1, message = "Limit must be at least 1")
            Integer limit) {

        log.info("Request received for minimum score: {} with limit: {}", query, limit);
        return ResponseEntity.ok(searchNewsService.searchArticles(query, limit));
    }
}
