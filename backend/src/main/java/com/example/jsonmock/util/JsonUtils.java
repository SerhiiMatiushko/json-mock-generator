package com.example.jsonmock.util;

import com.example.jsonmock.exception.InvalidJsonException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class JsonUtils {

    private final ObjectMapper objectMapper;
    private final int maxSizeBytes;

    public JsonUtils(ObjectMapper objectMapper,
                     @Value("${app.json.max-size-bytes:1048576}") int maxSizeBytes) {
        this.objectMapper = objectMapper;
        this.maxSizeBytes = maxSizeBytes;
    }

    public JsonNode parse(String input) {
        if (input == null || input.isBlank()) {
            throw new InvalidJsonException("JSON cannot be empty");
        }
        if (input.getBytes(StandardCharsets.UTF_8).length > maxSizeBytes) {
            throw new InvalidJsonException("JSON exceeds the 1 MB size limit");
        }
        try {
            return objectMapper.readTree(input);
        } catch (JsonProcessingException exception) {
            String location = exception.getLocation() == null
                    ? ""
                    : " at line %d, column %d".formatted(
                            exception.getLocation().getLineNr(), exception.getLocation().getColumnNr());
            throw new InvalidJsonException("Invalid JSON" + location + ": " + exception.getOriginalMessage(), exception);
        }
    }

    public String prettyPrint(JsonNode jsonNode) {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonNode);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not serialize JSON", exception);
        }
    }

    public ObjectMapper objectMapper() {
        return objectMapper;
    }
}
