package com.inshots.news.feed.service.impl;

import com.inshots.news.llm.groq.service.GroqService;
import com.inshots.news.feed.dto.NewsArticleResponseDto;
import com.inshots.news.feed.service.SummaryGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class GrogSummaryGenerator implements SummaryGenerator {

    private final GroqService groqService;

    @Override
    public <T extends NewsArticleResponseDto> T enrichWithLLMSummary(T newsArticleDto) {
        if (newsArticleDto.getLlmSummary() == null || newsArticleDto.getLlmSummary().isEmpty()) {
            try {
                String summary = groqService.generateSummaryForArticle(newsArticleDto.getTitle(), newsArticleDto.getDescription());
                newsArticleDto.setLlmSummary(summary);
            } catch (Exception e) {
                log.error("Error generating LLM summary for article: {}", newsArticleDto.getTitle(), e);
                newsArticleDto.setLlmSummary("Summary generation failed");
            }
        }
        return newsArticleDto;
    }
}
