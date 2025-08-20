package com.inshots.news.feed.service.impl;

import com.inshots.news.common.exception.SourceNotFoundException;
import com.inshots.news.feed.dto.NewsArticleResponseDto;
import com.inshots.news.feed.dto.NewsResponseDto;
import com.inshots.news.feed.dto.SourceResponseDto;
import com.inshots.news.feed.entity.NewsArticle;
import com.inshots.news.feed.enums.ErrorCode;
import com.inshots.news.feed.repository.NewsArticleRepository;
import com.inshots.news.feed.service.SourceNewsService;
import com.inshots.news.feed.service.SummaryGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.format.DateTimeFormatter;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class SourceNewsServiceImpl implements SourceNewsService {

    private final NewsArticleRepository newsArticleRepository;

    private final SummaryGenerator grogSummaryGenerator;

    @Override
    public List<String> getAllAvailableSources() {
        return newsArticleRepository.findAllDistinctSources();
    }

    @Override
    public List<Object[]> getSourceStatistics() {
        return newsArticleRepository.getArticleCountBySource();
    }

    @Transactional(readOnly = true)
    @Override
    public NewsResponseDto<SourceResponseDto> getArticlesBySource(String sourceName, Integer limit, Boolean exactMatch) {
        log.info("Fetching articles from source: '{}', limit: {}, exactMatch: {}", sourceName, limit, exactMatch);

        // Validate and clean source name
        String cleanSourceName = validateAndCleanSource(sourceName);

        // Set default limit
        int searchLimit = (limit != null && limit > 0) ? limit : 5;
        Pageable pageable = PageRequest.of(0, searchLimit);

        List<NewsArticle> articles;
        String searchType;

        if (Boolean.TRUE.equals(exactMatch)) {
            articles = newsArticleRepository.findBySourceNameIgnoreCaseOrderByPublicationDateDesc(cleanSourceName, pageable);
            searchType = "exact";
        } else {
            articles = newsArticleRepository.findBySourceNameContainingIgnoreCaseOrderByPublicationDateDesc(cleanSourceName, pageable);
            searchType = "partial";
        }

        if (articles.isEmpty()) {
            log.warn("No articles found from source: '{}'", sourceName);
            List<String> allSources = newsArticleRepository.findAllDistinctSources();
            boolean sourceExists = allSources.stream()
                    .anyMatch(source -> source.toLowerCase().contains(cleanSourceName.toLowerCase()));

            if (!sourceExists) {
                throw new SourceNotFoundException("Source not found: " + sourceName, ErrorCode.INVALID_SOURCE);
            }
        }

        SourceResponseDto metadata = calculateSourceMetadata(articles, sourceName, searchType);
        List<NewsArticleResponseDto> articleDTOs = articles.stream()
                .map(this::convertToDTO)
                .map(grogSummaryGenerator::enrichWithLLMSummary)
                .collect(Collectors.toList());

        return NewsResponseDto.<SourceResponseDto>builder()
                .articles(articleDTOs)
                .totalCount(articleDTOs.size())
                .query(sourceName)
                .endpoint("source")
                .metadata(metadata)
                .build();
    }

    private SourceResponseDto calculateSourceMetadata(List<NewsArticle> articles,
                                                      String requestedSource,
                                                      String searchType) {
        if (articles.isEmpty()) {
            return SourceResponseDto.builder()
                    .requestedSource(requestedSource)
                    .searchType(searchType)
                    .totalArticlesFromSource(0)
                    .build();
        }

        List<String> matchedSource = articles.stream().map(NewsArticle::getSourceName).distinct().toList();
        DoubleSummaryStatistics scoreStats = articles.stream()
                .mapToDouble(NewsArticle::getRelevanceScore)
                .summaryStatistics();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm:ss");
        String oldestDate = articles.stream()
                .map(NewsArticle::getPublicationDate)
                .min(java.time.LocalDateTime::compareTo)
                .map(date -> date.format(formatter))
                .orElse("N/A");

        String newestDate = articles.stream()
                .map(NewsArticle::getPublicationDate)
                .max(java.time.LocalDateTime::compareTo)
                .map(date -> date.format(formatter))
                .orElse("N/A");

        return SourceResponseDto.builder()
                .requestedSource(requestedSource)
                .matchedSource(matchedSource)
                .totalArticlesFromSource(articles.size())
                .searchType(searchType)
                .oldestArticleDate(oldestDate)
                .newestArticleDate(newestDate)
                .avgRelevanceScore(scoreStats.getAverage())
                .build();
    }

    private NewsArticleResponseDto convertToDTO(NewsArticle article) {
        // Get the primary category for display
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

    private String validateAndCleanSource(String sourceName) {
        if (!StringUtils.hasText(sourceName)) {
            throw new IllegalArgumentException("Source name cannot be empty");
        }
        return sourceName.trim();
    }
}
