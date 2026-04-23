package com.shoppulse.ai;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class AIService {

    private final WebClient webClient;
    private final String model;

    public AIService(
            @Value("${app.ai.anthropic-api-key}") String apiKey,
            @Value("${app.ai.model}") String model) {
        this.model = model;
        this.webClient = WebClient.builder()
                .baseUrl("https://api.anthropic.com/v1")
                .defaultHeader("x-api-key", apiKey)
                .defaultHeader("anthropic-version", "2023-06-01")
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

    public String generateCompletion(String prompt) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = webClient.post()
                    .uri("/messages")
                    .bodyValue(Map.of(
                            "model", model,
                            "max_tokens", 2048,
                            "messages", List.of(Map.of("role", "user", "content", prompt))
                    ))
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (response == null) return "Unable to generate insight.";

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> content = (List<Map<String, Object>>) response.get("content");
            if (content == null || content.isEmpty()) return "No content generated.";

            return (String) content.get(0).get("text");
        } catch (Exception e) {
            log.error("Claude API call failed", e);
            return "AI service temporarily unavailable.";
        }
    }
}
