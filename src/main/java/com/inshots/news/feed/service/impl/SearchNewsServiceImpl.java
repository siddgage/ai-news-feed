package com.inshots.news.feed.service.impl;

import com.inshots.news.feed.dto.NewsArticleResponseDto;
import com.inshots.news.feed.dto.NewsResponseDto;
import com.inshots.news.feed.dto.SearchResponseDto;
import com.inshots.news.feed.entity.NewsArticle;
import com.inshots.news.feed.repository.NewsArticleRepository;
import com.inshots.news.feed.service.SearchNewsService;
import com.inshots.news.feed.service.SummaryGenerator;
import com.inshots.news.feed.utils.JpaSpecificationsUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.DoubleSummaryStatistics;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class SearchNewsServiceImpl implements SearchNewsService {

    private final NewsArticleRepository newsArticleRepository;

    private final SummaryGenerator grogSummaryGenerator;

    @Transactional(readOnly = true)
    @Override
    public NewsResponseDto<SearchResponseDto> searchArticles(String searchQuery, Integer limit) {
        log.info("Searching articles with query: '{}'", searchQuery);

        String cleanQuery = searchQuery.trim();
        Pageable pageable = PageRequest.of(0, limit);
        List<NewsArticle> articles;

        if (cleanQuery.contains(" ")) {
            List<String> keywords = List.of(cleanQuery.split("\\s+"));
            log.info("split keywords are: {}", keywords);
            Specification<NewsArticle> searchQuerySpecificationForMultipleValues =
                    JpaSpecificationsUtils.getSearchQuerySpecificationForMultipleValues(keywords);
            Page<NewsArticle> articlePage = newsArticleRepository.findAll(searchQuerySpecificationForMultipleValues, pageable);
            articles = articlePage.getContent();
        } else {
            articles = newsArticleRepository
                    .findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrderByRelevanceScoreDescPublicationDateDesc(
                            cleanQuery, cleanQuery, pageable);
        }

        return buildResponse(articles, searchQuery);
    }

    private NewsResponseDto<SearchResponseDto> buildResponse(List<NewsArticle> articles, String searchQuery) {
        log.info("Building response for {} articles with query: '{}'", articles.size(), searchQuery);

        long startTime = System.currentTimeMillis();
        List<NewsArticleResponseDto> articleDTOs = articles.stream()
                .map(this::convertToDTO)
                .map(grogSummaryGenerator::enrichWithLLMSummary)
                .toList();

        SearchResponseDto metadata = calculateSearchMetadata(
                articles, searchQuery, System.currentTimeMillis() - startTime);

        return NewsResponseDto.<SearchResponseDto>builder()
                .articles(articleDTOs)
                .totalCount(articleDTOs.size())
                .query(searchQuery)
                .endpoint("search")
                .metadata(metadata)
                .build();
    }

    /**
     * Converts NewsArticle entity to DTO
     */
    private NewsArticleResponseDto convertToDTO(NewsArticle article) {
        try {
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
        } catch (Exception e) {
            log.error("Error converting article to DTO: {}", article.getId(), e);
            return NewsArticleResponseDto.builder()
                    .title(article.getTitle() != null ? article.getTitle() : "Title unavailable")
                    .description(article.getDescription())
                    .url(article.getUrl())
                    .publicationDate(article.getPublicationDate())
                    .sourceName(article.getSourceName())
                    .category("Uncategorized")
                    .relevanceScore(article.getRelevanceScore())
                    .llmSummary("Summary unavailable")
                    .build();
        }
    }

    private SearchResponseDto calculateSearchMetadata(List<NewsArticle> articles,
                                                      String searchQuery,
                                                      long searchTimeMs) {
        String[] keywords = searchQuery.trim().toLowerCase().split("\\s+");

        DoubleSummaryStatistics scoreStats = articles.stream()
                .mapToDouble(NewsArticle::getRelevanceScore)
                .summaryStatistics();

        String searchType = determineSearchType(searchQuery);

        return SearchResponseDto.builder()
                .originalQuery(searchQuery)
                .processedKeywords(keywords)
                .totalMatches(articles.size())
                .searchType(searchType)
                .searchTimeMs(searchTimeMs)
                .avgRelevanceScore(scoreStats.getAverage())
                .build();
    }

    private String determineSearchType(String query) {
        if (query.contains(" ")) {
            return "Multiple keyword search";
        } else {
            return "Single keyword search";
        }
    }
}
