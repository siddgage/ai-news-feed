package com.inshots.news.feed.service.impl;

import com.inshots.news.common.exception.CategoryNotFoundException;
import com.inshots.news.feed.dto.NewsArticleResponseDto;
import com.inshots.news.feed.dto.NewsResponseDto;
import com.inshots.news.feed.entity.NewsArticle;
import com.inshots.news.feed.enums.ErrorCode;
import com.inshots.news.feed.repository.CategoryRepository;
import com.inshots.news.feed.repository.NewsArticleRepository;
import com.inshots.news.feed.service.CategoryNewsService;
import com.inshots.news.feed.service.SummaryGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class CategoryNewsServiceImpl implements CategoryNewsService {

    private final NewsArticleRepository newsArticleRepository;
    private final CategoryRepository categoryRepository;
    private final SummaryGenerator grogSummaryGenerator;

    @Override
    @Transactional(readOnly = true)
    public NewsResponseDto<Object> getArticlesByCategory(String categoryName, Integer limit) {
        log.info("Fetching articles for category: {}", categoryName);

        if (!categoryRepository.existsByNameIgnoreCase(categoryName)) {
            throw new CategoryNotFoundException("Category not found: " + categoryName, ErrorCode.DB);
        }

        List<NewsArticle> articles = newsArticleRepository
                .findDistinctByArticleCategories_Category_NameIgnoreCaseOrderByPublicationDateDesc(categoryName);

        if (articles.isEmpty()) {
            log.warn("No articles found for category: {}", categoryName);
        }

        if (limit != null && limit > 0) {
            articles = articles.stream().limit(limit).toList();
        }

        List<NewsArticleResponseDto> articleDtoList = articles.stream()
                .map(this::convertToDTO)
                .map(grogSummaryGenerator::enrichWithLLMSummary)
                .toList();

        return NewsResponseDto.builder()
                .articles(articleDtoList)
                .totalCount(articleDtoList.size())
                .query(categoryName)
                .endpoint("category")
                .build();
    }

    private NewsArticleResponseDto convertToDTO(NewsArticle article) {
        String primaryCategory = article.getArticleCategories().stream()
                .findFirst()
                .map(ac -> ac.getCategory().getName())
                .orElse("Uncategorized");

        return NewsArticleResponseDto.builder()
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
                .build();
    }
}
