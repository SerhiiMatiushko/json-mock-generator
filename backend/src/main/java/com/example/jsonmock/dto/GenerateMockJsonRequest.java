package com.example.jsonmock.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GenerateMockJsonRequest(
        @NotBlank(message = "Source JSON is required")
        @Size(max = 1_048_576, message = "Source JSON must not exceed 1 MB")
        String sourceJson,
        @Size(max = 200_000, message = "Generation prompt is too large")
        String generationPrompt
) {
}
