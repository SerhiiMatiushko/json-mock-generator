package com.example.jsonmock.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AnalyzeJsonRequest(
        @NotBlank(message = "JSON input is required")
        @Size(max = 1_048_576, message = "JSON input must not exceed 1 MB")
        String jsonInput
) {
}
