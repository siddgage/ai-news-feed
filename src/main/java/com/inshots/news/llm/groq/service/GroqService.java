package com.inshots.news.llm.groq.service;

import com.inshots.news.llm.groq.dto.QueryAnalysisDto;
import reactor.core.publisher.Mono;

public interface GroqService {
    Mono<QueryAnalysisDto> analyzeQuery(String userQuery, String userLocation);

    Mono<String> generateSummary(String title, String description);

    String generateSummaryForArticle(String title, String description);
}
