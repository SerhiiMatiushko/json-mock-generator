package com.example.jsonmock.dto;

public record FieldDescriptionDto(
        String path,
        String type,
        String format,
        Object exampleValue,
        String description,
        String mockGenerationRule
) {
    public FieldDescriptionDto withDescription(String value) {
        return new FieldDescriptionDto(path, type, format, exampleValue, value, mockGenerationRule);
    }

    public FieldDescriptionDto withMockGenerationRule(String value) {
        return new FieldDescriptionDto(path, type, format, exampleValue, description, value);
    }
}
