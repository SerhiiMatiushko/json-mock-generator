package com.example.jsonmock.dto;

import java.util.List;

public record AnalyzeJsonResponse(
        boolean success,
        String description,
        String generationPrompt,
        List<FieldDescriptionDto> fields
) {
}
