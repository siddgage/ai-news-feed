package com.inshots.news.feed.service.impl;

import com.inshots.news.common.exception.InvalidScoreException;
import com.inshots.news.feed.dto.NewsArticleResponseDto;
import com.inshots.news.feed.dto.NewsResponseDto;
import com.inshots.news.feed.dto.ScoreResponseDto;
import com.inshots.news.feed.entity.NewsArticle;
import com.inshots.news.feed.enums.ErrorCode;
import com.inshots.news.feed.repository.NewsArticleRepository;
import com.inshots.news.feed.service.ScoreNewsService;
import com.inshots.news.feed.service.SummaryGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.DoubleSummaryStatistics;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ScoreNewsServiceImpl implements ScoreNewsService {

    private final NewsArticleRepository newsArticleRepository;
    private final SummaryGenerator grogSummaryGenerator;

    @Override
    @Transactional(readOnly = true)
    public NewsResponseDto<ScoreResponseDto> getArticlesByScore(Double minScore, Integer limit) {
        log.info("Fetching articles with minimum relevance score: {} and limit: {}", minScore, limit);

        // Validate score range
        validateScore(minScore);

        // Fetch articles by score
        List<NewsArticle> articles;
        if (limit != null && limit > 0) {
            articles = newsArticleRepository.findTopArticlesByRelevanceScore(minScore, limit);
        } else {
            articles = newsArticleRepository.findByRelevanceScoreGreaterThanEqualOrderByRelevanceScoreDesc(minScore);
            articles = articles.stream().limit(5).toList();
        }

        if (articles.isEmpty()) {
            log.warn("No articles found with minimum score: {}", minScore);
        }

        // Calculate score statistics
        DoubleSummaryStatistics scoreStats = articles.stream()
                .mapToDouble(NewsArticle::getRelevanceScore)
                .summaryStatistics();

        // Convert to DTOs and enrich with LLM summaries
        List<NewsArticleResponseDto> articleDTOs = articles.stream()
                .map(this::convertToDTO)
                .map(grogSummaryGenerator::enrichWithLLMSummary)
                .toList();

        // Create metadata
        ScoreResponseDto metadata = ScoreResponseDto.builder()
                .requestedMinScore(minScore)
                .actualHighestScore(scoreStats.getMax())
                .actualLowestScore(scoreStats.getMin())
                .totalFound(articleDTOs.size())
                .scoringCriteria("Articles ranked by relevance score (highest first)")
                .build();

        return NewsResponseDto.<ScoreResponseDto>builder()
                .articles(articleDTOs)
                .totalCount(articleDTOs.size())
                .query("minScore: " + minScore)
                .endpoint("score")
                .metadata(metadata)
                .build();
    }

    private void validateScore(Double minScore) {
        if (minScore == null) {
            throw new InvalidScoreException("Minimum score cannot be null", ErrorCode.INVALID_INPUT);
        }
        if (minScore < 0.0 || minScore > 1.0) {
            throw new InvalidScoreException("Score must be between 0.0 and 1.0, got: " + minScore,ErrorCode.INVALID_INPUT);
        }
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

    @Override
    public ScoreResponseDto getScoreStatistics() {
        List<NewsArticle> allArticles = newsArticleRepository.findAll();
        DoubleSummaryStatistics stats = allArticles.stream()
                .mapToDouble(NewsArticle::getRelevanceScore)
                .summaryStatistics();

        return ScoreResponseDto.builder()
                .actualHighestScore(stats.getMax())
                .actualLowestScore(stats.getMin())
                .totalFound((int) stats.getCount())
                .scoringCriteria("Overall score distribution in database")
                .build();
    }
}
