package com.example.jsonmock.service;

import com.example.jsonmock.dto.FieldDescriptionDto;
import com.example.jsonmock.prompt.PromptTemplates;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class AiJsonService {

    private static final Logger log = LoggerFactory.getLogger(AiJsonService.class);

    private final ObjectProvider<ChatClient> chatClientProvider;
    private final ObjectMapper objectMapper;

    public AiJsonService(ObjectProvider<ChatClient> chatClientProvider, ObjectMapper objectMapper) {
        this.chatClientProvider = chatClientProvider;
        this.objectMapper = objectMapper;
    }

    public boolean isAvailable() {
        return chatClientProvider.getIfAvailable() != null;
    }

    public List<FieldDescriptionDto> enrichFieldDescriptions(List<FieldDescriptionDto> fields) {
        log.info("Call method enrichFieldDescriptions()");
        log.info("isAvailable() == "+isAvailable());
        ChatClient chatClient = chatClientProvider.getIfAvailable();
        if (chatClient == null || fields.isEmpty()) {
            log.info("chatClient is NULL");
            return fields;
        }

        long startedAt = System.nanoTime();
        try {
            String response = chatClient.prompt()
                    .user(PromptTemplates.describeFieldsPrompt(fields))
                    .call()
                    .content();
            Map<String, Enrichment> enrichments = parseEnrichments(response);
            List<FieldDescriptionDto> result = fields.stream().map(field -> {
                Enrichment enrichment = enrichments.get(field.path());
                if (enrichment == null) return field;
                String description = nonBlankOr(enrichment.description(), field.description());
                String rule = nonBlankOr(enrichment.mockGenerationRule(), field.mockGenerationRule());
                return field.withDescription(description).withMockGenerationRule(rule);
            }).toList();
            log.info("AI field enrichment completed requestedFields={} enrichedFields={} durationMs={}",
                    fields.size(), enrichments.size(), elapsedMs(startedAt));
            return result;
        } catch (RuntimeException exception) {
            log.warn("AI field enrichment unavailable; using local analysis errorType={} durationMs={}",
                    exception.getClass().getSimpleName(), elapsedMs(startedAt));
            return fields;
        }
    }

    public String generateMockJson(String sourceJson, String generationPrompt) {
        ChatClient chatClient = chatClientProvider.getIfAvailable();
        if (chatClient == null) return null;
        long startedAt = System.nanoTime();
        try {
            String response = chatClient.prompt()
                    .user(PromptTemplates.generationPrompt(sourceJson, generationPrompt))
                    .call()
                    .content();
            String result = stripCodeFence(response);
            log.info("AI mock generation completed responseCharacters={} durationMs={}",
                    result.length(), elapsedMs(startedAt));
            return result;
        } catch (RuntimeException exception) {
            log.warn("AI mock generation unavailable; using local generator errorType={} durationMs={}",
                    exception.getClass().getSimpleName(), elapsedMs(startedAt));
            return null;
        }
    }

    private long elapsedMs(long startedAt) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt);
    }

    private Map<String, Enrichment> parseEnrichments(String response) {
        Map<String, Enrichment> enrichments = new HashMap<>();
        try {
            JsonNode root = objectMapper.readTree(stripCodeFence(response));
            if (!root.isArray()) return enrichments;
            for (JsonNode node : root) {
                String path = node.path("path").asText("");
                if (!path.isBlank()) {
                    enrichments.put(path, new Enrichment(
                            node.path("description").asText(""),
                            node.path("mockGenerationRule").asText("")));
                }
            }
        } catch (Exception exception) {
            log.warn("AI enrichment response was not valid JSON; using local descriptions");
        }
        return enrichments;
    }

    private String stripCodeFence(String response) {
        if (response == null) return "";
        String value = response.trim();
        if (value.startsWith("```")) {
            value = value.replaceFirst("^```(?:json)?\\s*", "")
                    .replaceFirst("\\s*```$", "");
        }
        return value.trim();
    }

    private String nonBlankOr(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    private record Enrichment(String description, String mockGenerationRule) {
    }
}
