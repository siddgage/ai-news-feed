package com.inshots.news.llm.groq.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inshots.news.llm.groq.config.GroqLlmConfig;
import com.inshots.news.llm.groq.dto.GroqRequestDto;
import com.inshots.news.llm.groq.dto.GroqResponseDto;
import com.inshots.news.llm.groq.dto.QueryAnalysisDto;
import com.inshots.news.llm.groq.service.GroqService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class GroqServiceImpl implements GroqService {
    private final WebClient webClient;
    private final GroqLlmConfig llmConfig;
    private final ObjectMapper objectMapper;

    public GroqServiceImpl(GroqLlmConfig groqLlmConfig, ObjectMapper objectMapper) {
        llmConfig = groqLlmConfig;
        this.objectMapper = objectMapper;
        webClient = WebClient.builder()
                .baseUrl(llmConfig.getBaseUrl())
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + llmConfig.getApiKey())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(10 * 1024 * 1024))
                .build();
    }

    @Override
    public Mono<QueryAnalysisDto> analyzeQuery(String userQuery, String userLocation) {
        String prompt = createAnalysisPrompt(userQuery, userLocation);

        GroqRequestDto request = GroqRequestDto.builder().model(llmConfig.getModel())
                .temperature(0.01)
                .maxTokens(500)
                .messages(List.of(new GroqRequestDto.Message("system", getSystemPrompt()),
                        new GroqRequestDto.Message("user", prompt)))
                .build();

        return retrieveResponse(request)
                .bodyToMono(GroqResponseDto.class)
                .timeout(Duration.ofSeconds(llmConfig.getTimeout()))
                .flatMap(this::parseAnalysisResponse)
                .doOnError(WebClientResponseException.class, ex -> {
                    log.error("LLM API error: Status {}, Body: {}", ex.getStatusCode(), ex.getResponseBodyAsString());
                })
                .onErrorResume(Exception.class, ex -> {
                    log.error("Error analyzing query: {}", ex.getMessage(), ex);
                    return Mono.just(createFallbackAnalysis(userQuery));
                });
    }

    @Override
    public Mono<String> generateSummary(String title, String description) {
        GroqRequestDto request = getGroqRequestDto(title, description);

        return retrieveResponse(request)
                .bodyToMono(GroqResponseDto.class)
                .timeout(Duration.ofSeconds(llmConfig.getTimeout()))
                .map(response -> {
                    if (!CollectionUtils.isEmpty(response.getChoices())) {
                        return response.getChoices().getFirst().getMessage().getContent().trim();
                    }
                    return "Summary not available.";
                })
                .onErrorReturn("Summary generation failed.");
    }


    @Override
    public String generateSummaryForArticle(String title, String description) {
        GroqRequestDto request = getGroqRequestDto(title, description);
        try {
        return retrieveResponse(request)
                .bodyToMono(Map.class)
                .timeout(Duration.ofSeconds(llmConfig.getTimeout()))
                .map(response -> {
                    log.info("Response for article: {}",response);
                    @SuppressWarnings("unchecked")
                    Map<String, Object> choice = ((java.util.List<Map<String, Object>>) response.get("choices")).getFirst();
                    @SuppressWarnings("unchecked")
                    Map<String, String> message = (Map<String, String>) choice.get("message");
                    return message.get("content").trim();
                })
                .block();
        } catch (Exception e) {
            log.error("Error calling LLM API for summary generation", e);
            return "Summary not available";
        }
    }

    private String createAnalysisPrompt(String userQuery, String userLocation) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Analyze this news query: \"").append(userQuery).append("\"");

        if (userLocation != null && !userLocation.trim().isEmpty()) {
            prompt.append("\nUser location context: ").append(userLocation);
        }

        return prompt.toString();
    }

    private Mono<QueryAnalysisDto> parseAnalysisResponse(GroqResponseDto response) {
        try {
            if (!CollectionUtils.isEmpty(response.getChoices())) {
                String content = response.getChoices().getFirst().getMessage().getContent().trim();
                content = content.replaceAll("`", "").trim();
                QueryAnalysisDto analysis = objectMapper.readValue(content, QueryAnalysisDto.class);

                if (analysis.getIntent() == null || analysis.getIntent().isEmpty()) {
                    analysis.setIntent("search");
                }

                return Mono.just(analysis);
            }
        } catch (Exception e) {
            log.error("Error parsing LLM response", e);
        }

        return Mono.error(new RuntimeException("Failed to parse LLM response"));
    }

    private QueryAnalysisDto createFallbackAnalysis(String userQuery) {
        QueryAnalysisDto fallback = new QueryAnalysisDto();
        fallback.setIntent("search");
        fallback.setSearchTerms(Arrays.asList(userQuery.toLowerCase().split("\\s+")));
        fallback.setEntities(List.of());
        fallback.setConcepts(List.of());
        return fallback;
    }

    private WebClient.ResponseSpec retrieveResponse(GroqRequestDto request) {
        return webClient.post()
                .uri("/chat/completions")
                .bodyValue(request)
                .retrieve();
    }

    private GroqRequestDto getGroqRequestDto(String title, String description) {
        String prompt = String.format(
                "Provide a concise 2-3 sentence summary of this news article:\nTitle: %s\nDescription: %s\nSummary:",
                title, description
        );

        return GroqRequestDto.builder()
                .model(llmConfig.getModel())
                .temperature(0.01)
                .maxTokens(500)
                .messages(List.of(
                        new GroqRequestDto.Message("system", "You are a news summarization assistant. Provide clear, concise summaries."),
                        new GroqRequestDto.Message("user", prompt)))
                .build();
    }


    private String getSystemPrompt() {
        return """
                You are a news query analysis assistant. Analyze user queries and return structured JSON with:
                - entities: List of people, organizations, locations, events mentioned
                - concepts: List of key topics/themes
                - intent: One of "category", "source", "search", "nearby", "score"
                - search_terms: Keywords for searching
                - category: If asking for specific category (Technology, Business, Sports, etc.)
                - source: If asking for specific news source
                - location: If location-based query, include name, and approximate coordinates if determinable
                
                Intent mapping:
                - "category": User wants news from specific category
                - "source": User wants news from specific source
                - "search": General search query
                - "nearby": Location-based news request
                - "score": User wants high-relevance/trending news
                
                Return only valid JSON, no additional text.
                """;
    }
}
