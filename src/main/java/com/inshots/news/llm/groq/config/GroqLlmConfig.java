package com.inshots.news.llm.groq.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "llm.groq")
@Getter
@Setter
public class GroqLlmConfig {
    private String apiKey;
    private String baseUrl;
    private String model;
    private int timeout;
}
