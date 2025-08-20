package com.inshots.news.feed.controller;

import com.inshots.news.feed.dto.NewsResponseDto;
import com.inshots.news.feed.service.CategoryNewsService;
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
import org.springframework.web.bind.annotation.*;

import static com.inshots.news.common.constants.UrlConstants.*;


@RestController
@RequestMapping(NEWS_SERVICE + API + V1)
@CrossOrigin(origins = "*")
@Validated
@Tag(name = "News Articles", description = "APIs for retrieving news articles")
@Slf4j
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryNewsService categoryNewsService;

    @GetMapping("/category")
    @Operation(
            summary = "Get articles by category",
            description = "Retrieve news articles from a specific category, ordered by publication date (most recent first)"
    )
    @ApiResponse(responseCode = "200", description = "Articles retrieved successfully")
    @ApiResponse(responseCode = "404", description = "Category not found")
    @ApiResponse(responseCode = "400", description = "Invalid request parameters")
    public ResponseEntity<NewsResponseDto<Object>> getArticlesByCategory(
            @Parameter(description = "Category name", example = "Technology")
            @RequestParam
            @NotBlank(message = "Category name cannot be blank")
            String category,

            @Parameter(description = "Maximum number of articles to return (default: 5)", example = "5")
            @RequestParam(defaultValue = "5")
            @Min(value = 1, message = "Limit must be at least 1")
            Integer limit) {
        log.info("Request received for category: {} with limit: {}", category, limit);

        NewsResponseDto<Object> response = categoryNewsService.getArticlesByCategory(category, limit);
        return ResponseEntity.ok(response);
    }
}
