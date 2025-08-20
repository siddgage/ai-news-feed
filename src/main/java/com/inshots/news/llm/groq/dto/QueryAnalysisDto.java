package com.inshots.news.llm.groq.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryAnalysisDto {
    private List<String> entities;
    private List<String> concepts;
    private String intent;
    @JsonProperty("search_terms")
    private List<String> searchTerms;
    private String category;
    private String source;
    private LocationInfo location;

    @Getter
    @Setter
    public static class LocationInfo {
        private String name;
        private Double latitude;
        private Double longitude;
        private Double radius;
    }
}
