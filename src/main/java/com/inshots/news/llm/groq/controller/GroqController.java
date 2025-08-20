package com.inshots.news.llm.groq.controller;

import com.inshots.news.llm.groq.dto.QueryAnalysisDto;
import com.inshots.news.llm.groq.service.GroqService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import static com.inshots.news.common.constants.UrlConstants.*;

@RestController
@RequestMapping(NEWS_SERVICE + API + V1 + LLM)
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class GroqController {

    private final GroqService groqService;

    @GetMapping("/analyze")
    public Mono<ResponseEntity<QueryAnalysisDto>> analyzeQuery(
            @RequestParam String query,
            @RequestParam(required = false) String location) {

        return groqService.analyzeQuery(query, location)
                .map(ResponseEntity::ok)
                .onErrorReturn(ResponseEntity.internalServerError().build());
    }

    @GetMapping("/summarize")
    public Mono<ResponseEntity<String>> generateSummary(
            @RequestParam String title,
            @RequestParam String description) {

        return groqService.generateSummary(title, description)
                .map(summary -> ResponseEntity.ok().body(summary))
                .onErrorReturn(ResponseEntity.internalServerError().body("Summary generation failed"));
    }
}
